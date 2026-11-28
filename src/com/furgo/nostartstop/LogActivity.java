package com.furgo.nostartstop;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.util.TypedValue;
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
    private static final int BG = 0xFF0B0E13;
    private static final int CARD = 0xFF151A22;
    private static final int CARD_EDGE = 0xFF232A35;
    private static final int TEXT = 0xFFEAEFF5;
    private static final int MUTED = 0xFF8792A2;
    private static final int WARN = 0xFFFFB02E;
    private static final int NEUTRAL = 0xFF1D2430;
    private static final int OFF_EDGE = 0xFF5B6678;
    private static final int MAX_LINES = 200;
    private static final long REREAD_MS = 2000;
    private static final int SHARE_LINES = 2000;
    private static final int SHARE_MAX_CHARS = 400 * 1024;   // well under the binder limit of an intent
    private static final String TIME_COLUMN = "00:00:00  ";   // the time and the two spaces before each message

    private final Handler handler = new Handler();
    private float density;
    private ScrollView scroll;
    private TextView logView;
    private String shown;            // the lines last drawn, so an unchanged file leaves the view alone
    private long readLength = -1, readModified = -1;   // the file as last read
    private ShareLine share;         // null when the build has no PostHog key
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

    @Override
    protected void onResume() {
        super.onResume();
        if (share != null) {
            Telemetry.onChange = shareChanged;
            Telemetry.refresh(this);
            share.resume();
        }
        reread.run();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(reread);
        if (share != null) {
            if (Telemetry.onChange == shareChanged) Telemetry.onChange = null;
            share.pause();
        }
        super.onPause();
    }

    private View build() {
        // One padding for both widths: the screen has a single column, so split screen needs no rebuild.
        int side = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(side, dp(8), side, dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(44));
        TextView title = text("LOG", 22, TEXT, true);
        title.setLetterSpacing(0.12f);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        boolean narrow = getResources().getConfiguration().screenWidthDp < 900;
        // Nothing leaves the head unit without one of these taps.
        headerButton(header, "Share", narrow, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmCarData(false);
            }
        });
        if (Build.VERSION.SDK_INT >= 29) {
            headerButton(header, narrow ? "Save" : "Save to Download", narrow, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmCarData(true);
                }
            });
        }
        headerButton(header, "Close", narrow, new View.OnClickListener() {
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

        scroll = new ScrollView(this);
        scroll.setBackgroundDrawable(shape(CARD, 16, 1, CARD_EDGE));
        logView = text("", 15, MUTED, false);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setLineSpacing(0, 1.2f);
        logView.setPadding(dp(20), dp(16), dp(20), dp(16));
        scroll.addView(logView, new FrameLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        scrollLp.topMargin = dp(12);
        root.addView(scroll, scrollLp);

        TextView path = text("Kept in the app's private storage. Use Share or Save to Download.", 13, MUTED, false);
        LinearLayout.LayoutParams pathLp = new LinearLayout.LayoutParams(-1, -2);
        pathLp.topMargin = dp(8);
        root.addView(path, pathLp);
        // Drops taps while another app's window covers this one.
        root.setFilterTouchesWhenObscured(true);
        return root;
    }

    private void headerButton(LinearLayout header, String label, boolean narrow, View.OnClickListener onClick) {
        TextView b = text(label, 16, TEXT, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(narrow ? 14 : 24), 0, dp(narrow ? 14 : 24), 0);
        b.setBackgroundDrawable(shape(NEUTRAL, 16, 2, OFF_EDGE));
        b.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(48));
        lp.leftMargin = dp(8);
        header.addView(b, lp);
    }

    /** Hands the newest lines to an app the user picks, as plain text. */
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
                .setTitle("The log holds raw car data")
                .setMessage("It was recorded with Record car data and may include vehicle details such as the VIN."
                        + (save ? " The app's own log is private, but the copy in Download can be read by other apps on the "
                        + "head unit." : ""))
                .setPositiveButton(save ? "Save anyway" : "Share anyway", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        if (save) saveLog();
                        else shareLog();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        // An overlay from another app must not be able to answer it.
        dialog.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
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

    private void shareLog() {
        StringBuilder sb = new StringBuilder();
        for (String line : LogFile.tail(this, SHARE_LINES)) sb.append(line).append('\n');
        if (sb.length() > SHARE_MAX_CHARS) {
            int cut = sb.indexOf("\n", sb.length() - SHARE_MAX_CHARS);
            sb.delete(0, cut < 0 ? sb.length() - SHARE_MAX_CHARS : cut + 1);
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "No Start-Stop log " + Version.label(MainActivity.versionName(this)));
        send.putExtra(Intent.EXTRA_TEXT, sb.toString());
        try {
            startActivity(Intent.createChooser(send, "Share the log"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app on this head unit can receive it.", Toast.LENGTH_LONG).show();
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
                    message = "Saved to Download/" + savedName(resolver, uri, name);
                } catch (Exception e) {
                    if (uri != null) {
                        try {
                            resolver.delete(uri, null, null);
                        } catch (RuntimeException ignored) {
                            // The failure below is what the user needs to see.
                        }
                    }
                    message = "Could not save the log: " + (e.getMessage() != null ? e.getMessage() : e.toString());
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
        ArrayDeque<String> lines = LogFile.tail(this, MAX_LINES);
        int left = lines.size();
        for (String s : lines) {
            all.append(s).append('\n');
            String line = LogLine.text(s);
            int start = sb.length();
            sb.append(line);
            if (--left > 0) sb.append('\n');
            if (LogLine.warn(line)) {
                sb.setSpan(new ForegroundColorSpan(WARN), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (line.length() > TIME_COLUMN.length() && line.charAt(2) == ':') {
                sb.setSpan(new LeadingMarginSpan.Standard(0, indent), start, sb.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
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

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        v.setTextColor(color);
        v.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return v;
    }

    private GradientDrawable shape(int fill, int radiusDp, int strokeDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) d.setStroke(dp(strokeDp), stroke);
        return d;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
