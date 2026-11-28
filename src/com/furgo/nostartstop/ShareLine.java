package com.furgo.nostartstop;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The diagnostics line: a 2 dp bar, a dot and the text of {@link ShareStatus}, drawn from {@link Telemetry}. */
final class ShareLine {
    private static final int TEXT = 0xFFEAEFF5;
    private static final int MUTED = 0xFF8792A2;
    private static final int ACCENT = 0xFF35D6A0;
    private static final int WARN = 0xFFFFB02E;
    private static final int CARD_EDGE = 0xFF232A35;
    private static final int OFF_EDGE = 0xFF5B6678;

    final LinearLayout view;
    private final Context context;
    private final float density;
    private final Handler handler = new Handler();
    private final TextView text;
    private final View dot, fill, rest;
    private ObjectAnimator pulse;
    private boolean live;   // resumed: only then may it pulse or wait for its next change

    private final Runnable recheck = new Runnable() {
        @Override
        public void run() {
            render();
        }
    };

    /** What diagnostics sharing is doing right now. */
    static ShareStatus now(Context c) {
        return ShareStatus.of(Prefs.telemetry(c), Telemetry.sending, Telemetry.sendDone, Telemetry.sendTotal,
                Telemetry.failed, Telemetry.waiting, Telemetry.waitingDays, Telemetry.lastSent,
                Telemetry.lastSentAt, System.currentTimeMillis());
    }

    ShareLine(Context c, float textSp) {
        context = c;
        density = c.getResources().getDisplayMetrics().density;
        view = new LinearLayout(c);
        view.setOrientation(LinearLayout.VERTICAL);
        LinearLayout rule = new LinearLayout(c);
        rule.setBackgroundColor(CARD_EDGE);
        fill = new View(c);
        fill.setBackgroundColor(ACCENT);
        rest = new View(c);
        rule.addView(fill, new LinearLayout.LayoutParams(0, -1, 0));
        rule.addView(rest, new LinearLayout.LayoutParams(0, -1, 1));
        view.addView(rule, new LinearLayout.LayoutParams(-1, dp(2)));
        LinearLayout line = new LinearLayout(c);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, dp(8), 0, 0);
        dot = new View(c);
        line.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));
        text = new TextView(c);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, -2, 1f);
        textLp.leftMargin = dp(10);
        line.addView(text, textLp);
        view.addView(line, new LinearLayout.LayoutParams(-1, -2));
    }

    void resume() {
        live = true;
        render();
    }

    void pause() {
        live = false;
        handler.removeCallbacks(recheck);
        stopPulse();
    }

    void render() {
        handler.removeCallbacks(recheck);
        ShareStatus st = now(context);
        if (st.recheckMs >= 0 && live) handler.postDelayed(recheck, st.recheckMs);
        // A failed send is tried again later without a tap: after the backoff with the next log line, and by the
        // background job once there is a network.
        text.setText(st.dot == ShareStatus.FAILED ? Tr.t("{0}. Retries by itself.", st.text) : st.text);
        text.setTextColor(st.bright ? TEXT : MUTED);
        if (((LinearLayout.LayoutParams) fill.getLayoutParams()).weight != st.fill) {
            fill.setLayoutParams(new LinearLayout.LayoutParams(0, -1, st.fill));
            rest.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1 - st.fill));
        }
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        if (st.dot == ShareStatus.RING) d.setStroke(dp(1.5f), OFF_EDGE);
        else d.setColor(st.dot == ShareStatus.FAILED ? WARN : st.dot == ShareStatus.WAITING ? MUTED : ACCENT);
        dot.setBackgroundDrawable(d);
        String state = st.dot == ShareStatus.RING ? Tr.t("Diagnostics off") : st.dot == ShareStatus.FAILED
                ? Tr.t("Diagnostics failed") : st.dot == ShareStatus.WAITING ? Tr.t("Diagnostics waiting")
                : st.pulse ? Tr.t("Diagnostics sending") : Tr.t("Diagnostics on");
        dot.setContentDescription(state);
        view.setContentDescription(state + ": " + text.getText());
        if (!st.pulse || !live) {
            stopPulse();
        } else if (pulse == null) {
            pulse = ObjectAnimator.ofFloat(dot, "alpha", 1f, 0.35f);
            pulse.setDuration(700);
            pulse.setInterpolator(new LinearInterpolator());
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setRepeatMode(ValueAnimator.REVERSE);
            pulse.start();
        }
    }

    private void stopPulse() {
        if (pulse == null) return;
        pulse.cancel();
        pulse = null;
        dot.setAlpha(1f);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
