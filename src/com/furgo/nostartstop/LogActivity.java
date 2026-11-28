package com.furgo.nostartstop;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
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

import java.io.File;
import java.util.ArrayDeque;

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
    private static final String TIME_COLUMN = "00:00:00  ";   // the time and the two spaces before each message

    private final Handler handler = new Handler();
    private float density;
    private ScrollView scroll;
    private TextView logView;
    private String shown;            // the lines last drawn, so an unchanged file leaves the view alone
    private long readLength = -1, readModified = -1;   // the file as last read
    private ShareLine share;         // null when the build has no PostHog key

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
        TextView close = text("Close", 16, TEXT, true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(28), 0, dp(28), 0);
        close.setBackgroundDrawable(shape(NEUTRAL, 16, 2, OFF_EDGE));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(-2, dp(48)));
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

        TextView path = text("Android/data/com.furgo.nostartstop/files/nostartstop.log on the head unit's "
                + "internal storage", 13, MUTED, false);
        LinearLayout.LayoutParams pathLp = new LinearLayout.LayoutParams(-1, -2);
        pathLp.topMargin = dp(8);
        root.addView(path, pathLp);
        return root;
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
