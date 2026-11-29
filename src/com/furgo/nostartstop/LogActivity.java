package com.furgo.nostartstop;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/** The last lines of the log file, opened from Settings. Shows the diagnostics line above them. */
public class LogActivity extends Activity {
    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final int WARN = Ui.WARN;
    private static final int MAX_LINES = 200;
    private static final long REREAD_MS = 2000;
    private static final String TIME_COLUMN = "00:00:00  ";   // the time and the two spaces before each message

    private final Handler handler = new Handler();
    private float density;
    private ScrollView scroll;
    private TextView logView;
    private String shown;            // the lines last drawn, so an unchanged file leaves the view alone
    private long readLength = -1, readModified = -1;   // the file as last read
    private ShareLine share;         // null when the build has no PostHog key
    private boolean sharing;
    private boolean uploading;
    private boolean builtNarrow, resumed;
    private boolean saving;

    private final Runnable reread = new Runnable() {
        @Override
        public void run() {
            readLog();
            handler.postDelayed(this, REREAD_MS);
        }
    };

    private final Runnable shareChanged = new Runnable() {
        @Override
        public void run() {
            share.render();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        setContentView(build());
    }

    /** Split screen opens and closes without a restart: rebuild when the window crosses the narrow width. */
    @Override
    public void onConfigurationChanged(android.content.res.Configuration c) {
        super.onConfigurationChanged(c);
        if ((c.screenWidthDp < 900) == builtNarrow) return;
        if (resumed) stopWatching();
        // The new view is empty: read and draw the file again.
        shown = null;
        readLength = -1;
        readModified = -1;
        setContentView(build());
        if (resumed) startWatching();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        startWatching();
    }

    private void startWatching() {
        if (share != null) {
            Telemetry.onChange = shareChanged;
            Telemetry.refresh(this);
            share.resume();
        }
        reread.run();
    }

    @Override
    protected void onPause() {
        resumed = false;
        stopWatching();
        super.onPause();
    }

    private void stopWatching() {
        handler.removeCallbacks(reread);
        if (share != null) {
            if (Telemetry.onChange == shareChanged) Telemetry.onChange = null;
            share.pause();
        }
    }

    private View build() {
        // One padding for both widths.
        int side = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        // A flat ground: the lines are the content.
        root.setBackgroundColor(Ui.BG_TOP);
        root.setPadding(side, 0, side, dp(12));

        LinearLayout header = new LinearLayout(this);
        boolean narrow = getResources().getConfiguration().screenWidthDp < 900;
        builtNarrow = narrow;
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(64));
        TextView title = Ui.text(this, Tr.t("LOG"), 20, TEXT, Ui.medium());
        title.setLetterSpacing(0.12f);
        // Narrow, the buttons get their own row under the title, sharing its width.
        LinearLayout actions = header;
        if (narrow) {
            header.setOrientation(LinearLayout.VERTICAL);
            header.setGravity(Gravity.START);
            header.addView(title, new LinearLayout.LayoutParams(-2, -2));
            actions = new LinearLayout(this);
            actions.setPadding(0, dp(8), 0, 0);
            header.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        } else {
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        // Nothing leaves the head unit without one of these taps.
        headerButton(actions, Tr.t("Share"), narrow, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmCarData(false);
            }
        });
        if (Build.VERSION.SDK_INT >= 29) {
            headerButton(actions, narrow ? Tr.t("Save") : Tr.t("Save to Download"), narrow, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmCarData(true);
                }
            });
        }
        if (Telemetry.configured()) {
            headerButton(actions, narrow ? Tr.t("Send") : Tr.t("Send to developer"), narrow, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmUpload();
                }
            });
        }
        headerButton(actions, Tr.t("Close"), narrow, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        if (Telemetry.configured()) {
            share = new ShareLine(this, 16);
            LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(-1, -2);
            shareLp.topMargin = dp(8);
            root.addView(share.view, shareLp);
        }

        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, 1);
        lineLp.topMargin = dp(12);
        root.addView(Ui.line(this), lineLp);
        scroll = new ScrollView(this);
        logView = Ui.body(this, "", 15, Ui.REASON);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setLineSpacing(0, 1.2f);
        logView.setPadding(0, dp(12), 0, dp(12));
        scroll.addView(logView, new FrameLayout.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(Ui.line(this), new LinearLayout.LayoutParams(-1, 1));

        TextView path = Ui.body(this, Tr.t("Kept in the app's private storage. Use Share or Save to Download."), 14, MUTED);
        LinearLayout.LayoutParams pathLp = new LinearLayout.LayoutParams(-1, -2);
        pathLp.topMargin = dp(8);
        root.addView(path, pathLp);
        // Drops taps while another app's window covers this one.
        root.setFilterTouchesWhenObscured(true);
        return root;
    }

    private void headerButton(LinearLayout header, String label, boolean narrow, View.OnClickListener onClick) {
        TextView b = Ui.text(this, label, 16, TEXT, Ui.medium());
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(narrow ? 14 : 24), 0, dp(narrow ? 14 : 24), dp(Ui.shadowDp()));
        b.setBackgroundDrawable(Ui.neutral(this));
        b.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = narrow ? new LinearLayout.LayoutParams(0, dp(48 + Ui.shadowDp()), 1f)
                : new LinearLayout.LayoutParams(-2, dp(48 + Ui.shadowDp()));
        if (!narrow || header.getChildCount() > 0) lp.leftMargin = dp(8);
        b.setSingleLine(true);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(b, lp);
    }

    /**
     * Raw car data (Record car data) may hold the VIN: the log then leaves the app only after a warning. A saved file
     * sits in Download, where other apps on the head unit can read it.
     */
    private void confirmCarData(final boolean save) {
        // Record car data on now may add such lines after this check; otherwise both files, all of what Save copies.
        boolean carData = Prefs.captureFrames(this) || holdsCarData(LogFile.file(this))
                || holdsCarData(new java.io.File(LogFile.file(this).getPath() + ".1"));
        if (!carData) {
            if (save) saveLog();
            else shareLog();
            return;
        }
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle(Tr.t("The log holds raw car data"))
                .setMessage(Tr.t("It was recorded with Record car data and may include vehicle details such as the VIN.")
                        + (save ? " " + Tr.t("The app's own log is private, but the copy in Download can be read by other "
                        + "apps on the head unit.") : ""))
                .setPositiveButton(save ? Tr.t("Save anyway") : Tr.t("Share anyway"), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        if (save) saveLog();
                        else shareLog();
                    }
                })
                .setNegativeButton(Tr.t("Cancel"), null)
                .show();
        // An overlay from another app must not be able to answer it.
        dialog.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
    }

    /** Says what goes before the whole log leaves for the developer; asked on every tap. */
    private void confirmUpload() {
        if (uploading) return;
        boolean carData = Prefs.captureFrames(this) || holdsCarData(LogFile.file(this))
                || holdsCarData(new java.io.File(LogFile.file(this).getPath() + ".1"));
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle(Tr.t("Send the whole log to the developer?"))
                .setMessage(Tr.t("It goes to the developer's PostHog project with the app version, the Android version "
                        + "and the head unit model. You get a code to quote when you report the problem.")
                        + (carData ? " " + Tr.t("It was recorded with Record car data and may include vehicle details "
                        + "such as the VIN.") : ""))
                .setPositiveButton(Tr.t("Send"), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        upload();
                    }
                })
                .setNegativeButton(Tr.t("Cancel"), null)
                .show();
        dialog.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
    }

    private void upload() {
        uploading = true;
        Toast.makeText(this, Tr.t("Sending the log…"), Toast.LENGTH_SHORT).show();
        File current = LogFile.file(this);
        java.util.List<File> files = java.util.Arrays.asList(new File(current.getPath() + ".1"), current);
        Telemetry.uploadLog(this, files, new Telemetry.UploadResult() {
            @Override
            public void done(String code) {
                uploading = false;
                LogFile.append(LogActivity.this, code != null ? "log sent to the developer, code " + code
                        : "log upload failed");
                if (isFinishing()) return;
                if (code == null) {
                    Toast.makeText(getApplicationContext(), Tr.t("Could not send the log. Check the internet "
                            + "connection and try again."), Toast.LENGTH_LONG).show();
                    return;
                }
                android.app.AlertDialog shown = new android.app.AlertDialog.Builder(LogActivity.this)
                        .setTitle(Tr.t("Log sent"))
                        .setMessage(Tr.t("Quote this code when you report the problem: {0}", code))
                        .setPositiveButton(Tr.t("OK"), null)
                        .show();
                shown.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
            }
        });
    }

    private static boolean holdsCarData(java.io.File f) {
        if (!f.exists()) return false;
        synchronized (LogFile.class) {
            try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(
                    new java.io.FileInputStream(f), "UTF-8"))) {
                for (String line = r.readLine(); line != null; line = r.readLine()) {
                    if (LogLine.carData(line)) return true;
                }
                return false;
            } catch (java.io.IOException e) {
                // Unreadable: warn rather than let it out unchecked.
                return true;
            }
        }
    }

    /**
     * The whole log, the rotated part first, as a .txt file: head units rarely have a mail or chat app for text, but
     * Bluetooth and Quick Share send files to a phone.
     */
    private void shareLog() {
        if (sharing) return;
        sharing = true;
        final String name = "nostartstop-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".txt";
        final File current = LogFile.file(this);
        final File older = new File(current.getPath() + ".1");
        final File dir = LogShareProvider.dir(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String failure = null;
                try {
                    if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("no share folder");
                    File[] old = dir.listFiles();
                    if (old != null) for (File f : old) f.delete();
                    OutputStream out = new java.io.FileOutputStream(new File(dir, name));
                    try {
                        synchronized (LogFile.class) {
                            if (older.exists()) copy(older, out);
                            if (current.exists()) copy(current, out);
                        }
                    } finally {
                        out.close();
                    }
                } catch (IOException e) {
                    failure = e.getMessage() != null ? e.getMessage() : e.toString();
                }
                final String shownFailure = failure;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        sharing = false;
                        if (isFinishing()) return;
                        if (shownFailure != null) {
                            Toast.makeText(getApplicationContext(), Tr.t("Could not share the log: {0}", shownFailure),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        sendFile(name);
                    }
                });
            }
        }).start();
    }

    private void sendFile(String name) {
        Uri uri = LogShareProvider.uri(name);
        String title = "No Start-Stop log " + Version.label(MainActivity.versionName(this));
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.putExtra(Intent.EXTRA_SUBJECT, title);
        send.putExtra(Intent.EXTRA_TITLE, name);
        // The grant goes with the clip to whichever app the chooser starts, and to no other.
        send.setClipData(android.content.ClipData.newUri(getContentResolver(), name, uri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(send, Tr.t("Share the log")));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, Tr.t("No app on this head unit can receive it."), Toast.LENGTH_LONG).show();
        }
    }

    /** Android 10 and later: the whole log, the rotated part first, into Download. Needs no permission there. */
    private void saveLog() {
        if (saving || Build.VERSION.SDK_INT < 29) return;
        saving = true;
        final String name = "nostartstop-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".log";
        final File current = LogFile.file(this);
        final File older = new File(current.getPath() + ".1");
        final ContentResolver resolver = getContentResolver();
        new Thread(new Runnable() {
            @Override
            public void run() {
                String message;
                Uri uri = null;
                try {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    v.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                    v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    v.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) throw new IOException("Android refused the new file");
                    OutputStream out = resolver.openOutputStream(uri);
                    if (out == null) throw new IOException("Android gave no file to write");
                    try {
                        synchronized (LogFile.class) {
                            if (older.exists()) copy(older, out);
                            if (current.exists()) copy(current, out);
                        }
                    } finally {
                        out.close();
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(uri, done, null, null);
                    message = Tr.t("Saved to Download/{0}", savedName(resolver, uri, name));
                } catch (Exception e) {
                    if (uri != null) {
                        try {
                            resolver.delete(uri, null, null);
                        } catch (RuntimeException ignored) {
                            // The failure below is what the user needs to see.
                        }
                    }
                    message = Tr.t("Could not save the log: {0}", e.getMessage() != null ? e.getMessage() : e.toString());
                }
                final String shownMessage = message;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        saving = false;
                        Toast.makeText(getApplicationContext(), shownMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    /** The name Android gave the file, which may differ from the one asked for. */
    private static String savedName(ContentResolver resolver, Uri uri, String asked) {
        Cursor c = resolver.query(uri, new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null);
        if (c == null) return asked;
        try {
            return c.moveToFirst() && c.getString(0) != null ? c.getString(0) : asked;
        } finally {
            c.close();
        }
    }

    private static void copy(File f, OutputStream out) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            in.close();
        }
    }

    /** Reads the file again; follows the newest line only while the view is already at the bottom. */
    private void readLog() {
        File f = LogFile.file(this);
        long length = f.length(), modified = f.lastModified();
        if (length == readLength && modified == readModified) return;
        readLength = length;
        readModified = modified;
        StringBuilder all = new StringBuilder();
        SpannableStringBuilder sb = new SpannableStringBuilder();
        // Wrapped lines start under the message, not under the time.
        int indent = Math.round(logView.getPaint().measureText(TIME_COLUMN));
        int bar = dp(3), gap = dp(12);
        ArrayDeque<String> lines = LogFile.tail(this, MAX_LINES);
        int left = lines.size();
        for (String s : lines) {
            all.append(s).append('\n');
            String line = LogLine.text(s);
            int start = sb.length();
            sb.append(line);
            if (--left > 0) sb.append('\n');
            boolean warn = LogLine.warn(line);
            boolean timed = line.length() > TIME_COLUMN.length() && line.charAt(2) == ':';
            if (warn) {
                sb.setSpan(new ForegroundColorSpan(WARN), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if (timed) {
                sb.setSpan(new ForegroundColorSpan(MUTED), start, start + TIME_COLUMN.length() - 2,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            sb.setSpan(new Margin(gap, timed ? indent : 0, bar, warn ? WARN : 0), start, sb.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        String now = all.toString();
        if (now.equals(shown)) return;
        boolean follow = shown == null
                || scroll.getScrollY() + scroll.getHeight() >= logView.getHeight() - dp(24);
        shown = now;
        logView.setText(sb);
        if (follow) {
            scroll.post(new Runnable() {
                @Override
                public void run() {
                    scroll.scrollTo(0, Math.max(0, logView.getHeight() - scroll.getHeight()));
                }
            });
        }
    }

    /** The same margin before every line, a 3 dp bar in it for a warning, and wrapped lines under the message. */
    private static final class Margin implements LeadingMarginSpan {
        private final int gap, indent, bar, color;

        Margin(int gap, int indent, int bar, int color) {
            this.gap = gap;
            this.indent = indent;
            this.bar = bar;
            this.color = color;
        }

        @Override
        public int getLeadingMargin(boolean first) {
            return gap + (first ? 0 : indent);
        }

        @Override
        public void drawLeadingMargin(Canvas c, Paint p, int x, int dir, int top, int baseline, int bottom,
                CharSequence text, int start, int end, boolean first, Layout layout) {
            if (color == 0) return;
            Paint.Style style = p.getStyle();
            int was = p.getColor();
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);
            c.drawRect(Math.min(x, x + dir * bar), top, Math.max(x, x + dir * bar), bottom, p);
            p.setStyle(style);
            p.setColor(was);
        }
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
