package com.furgo.nostartstop;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.LinearInterpolator;

/**
 * The stop-start gauge: a 270 degree ring that only draws. The words over it are TextViews. OFF is a full arc with a
 * glow, ON a thin line with a needle dot at its start, UNKNOWN a dashed quarter arc. Touch and hold for HOLD_MS
 * switches, through the same path as the button. One animator at a time; none runs while idle.
 */
final class StateRing extends View {
    private static final float START = 135, SWEEP = 270;
    private static final int TICKS = 28;
    private static final int[] GLOW_ALPHA = {0x10, 0x1A, 0x26};
    private static final float[] GLOW_EXTRA_DP = {24, 16, 8};
    static final long HOLD_MS = 700;

    interface Listener {
        /** The ring was held for HOLD_MS, or its accessibility action ran. */
        void onHeld();
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wash = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arc = new RectF();
    private final RectF outer = new RectF();
    private final float density;
    private float[] ticks = new float[0];
    private DashPathEffect dash;
    private boolean wide = true;
    private float stroke, pad, maxDiameter;
    private float cx, cy, radius, washRadius, bezel;

    private int state = AssumedState.UNKNOWN;
    private int color = Ui.WARN;
    private int washColor;
    /** How much of the 270 degrees the solid arc covers: 1 for OFF, 0 for ON. */
    private float progress;
    private boolean dim;
    private float glow = 1;
    private float ripple = -1;    // 0..1 while the confirmation ring expands
    private float hold;           // 0..1 while the ring is held
    private ValueAnimator anim;
    private Listener listener;
    private boolean holding;
    private final ArgbEvaluator argb = new ArgbEvaluator();

    private final Runnable held = new Runnable() {
        @Override
        public void run() {
            endHold();
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (listener != null) listener.onHeld();
        }
    };

    StateRing(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        paint.setStyle(Paint.Style.STROKE);
        setWide(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setFocusable(true);
        // An overlay from another app must not be able to hold the ring for the user.
        setFilterTouchesWhenObscured(true);
    }

    void setListener(Listener l) {
        listener = l;
    }

    /** Wide: 280 dp, ticks and bezel. Narrow: 152 dp in a 176 dp slot, two glow layers. */
    void setWide(boolean w) {
        wide = w;
        stroke = dp(w ? 16 : 10);
        pad = dp(w ? 28 : 12);
        maxDiameter = dp(w ? 280 : 152);
        if (getWidth() > 0) onSizeChanged(getWidth(), getHeight(), 0, 0);
        invalidate();
    }

    static int color(int state) {
        return state == AssumedState.OFF ? Ui.ACCENT : state == AssumedState.ON ? Ui.TEXT : Ui.WARN;
    }

    /** Shows the state at once, in its colour or in tint when that is not 0. */
    void show(int state, int tint) {
        stop();
        this.state = state;
        color = tint != 0 ? tint : color(state);
        progress = state == AssumedState.OFF ? 1 : 0;
        glow = 1;
        ripple = -1;
        updateWash();
        invalidate();
    }

    /**
     * Moves to a new state: the sweep in 520 ms, the colour in 320 ms (to tint when not 0). pulse: the glow flares
     * once, after a switch was sent. confirm: a thin ring expands and fades, when the car confirmed the state.
     */
    void transition(int to, int tint, boolean pulse, boolean confirm) {
        stop();
        final int fromColor = color, toColor = tint != 0 ? tint : color(to);
        final float fromProgress = to == AssumedState.UNKNOWN ? 0 : state == AssumedState.UNKNOWN ? 0 : progress;
        final float toProgress = to == AssumedState.OFF ? 1 : 0;
        final boolean flare = pulse, rings = confirm;
        state = to;
        updateWash();
        if (!Motion.on(getContext())) {
            show(to, tint);
            return;
        }
        final long total = Math.max(rings ? 600 : 520, flare ? 700 : 0);
        play(total, new Step() {
            @Override
            public void at(float t) {
                color = (Integer) argb.evaluate(Math.min(1, t / 320), fromColor, toColor);
                float s = Math.min(1, t / 520);
                progress = fromProgress + (toProgress - fromProgress) * (1 - (1 - s) * (1 - s));
                glow = !flare ? 1 : t < 240 ? 1 + 1.2f * t / 240 : t < 700 ? 2.2f - 1.2f * (t - 240) / 460 : 1;
                ripple = rings && t < 600 ? t / 600 : -1;
            }
        });
    }

    /** Only the colour: to tint, or back to the state's colour when tint is 0. */
    void tint(int tint, long ms) {
        stop();
        final int fromColor = color, toColor = tint != 0 ? tint : color(state);
        if (fromColor == toColor) return;
        if (!Motion.on(getContext())) {
            color = toColor;
            invalidate();
            return;
        }
        final float span = ms;
        play(ms, new Step() {
            @Override
            public void at(float t) {
                color = (Integer) argb.evaluate(Math.min(1, t / span), fromColor, toColor);
            }
        });
    }

    private interface Step {
        void at(float ms);
    }

    /** Runs step over total ms of unscaled time; the system scales the real duration. */
    private void play(final long total, final Step step) {
        final ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(total);
        a.setInterpolator(new LinearInterpolator());
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator v) {
                step.at(v.getAnimatedFraction() * total);
                invalidate();
            }
        });
        anim = a;
        a.start();
    }

    /** Ends the running animation at its end values. */
    void stop() {
        ValueAnimator a = anim;
        anim = null;
        if (a != null) a.end();
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        endHold();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float dx = e.getX() - cx, dy = e.getY() - cy;
        boolean inside = dx * dx + dy * dy <= (radius + stroke) * (radius + stroke);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!inside || !isEnabled()) return false;
                startHold();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!inside) endHold();
                return holding;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                endHold();
                return true;
            default:
                return holding;
        }
    }

    private void startHold() {
        endHold();
        stop();
        holding = true;
        // The timer decides, never the animation: at animator scale 0 an animation ends at once.
        postDelayed(held, HOLD_MS);
        if (!Motion.on(getContext())) return;
        play(HOLD_MS, new Step() {
            @Override
            public void at(float t) {
                hold = holding ? t / HOLD_MS : 0;
            }
        });
    }

    /** Drops a hold in progress, so nothing is sent once the screen is left. */
    void cancelHold() {
        endHold();
    }

    private void endHold() {
        removeCallbacks(held);
        if (!holding && hold == 0) return;
        holding = false;
        stop();
        hold = 0;
        invalidate();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setLongClickable(true);
        info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                Tr.t("Switch stop-start")));
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK) {
            if (listener != null) listener.onHeld();
            return true;
        }
        return super.performAccessibilityAction(action, args);
    }

    /** While the car cannot be reached: half strength and no glow. */
    void setDim(boolean d) {
        if (d == dim) return;
        dim = d;
        setAlpha(d ? 0.5f : 1f);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float d = Math.min(maxDiameter, Math.min(w, h) - 2 * pad);
        cx = w / 2f;
        cy = h / 2f;
        radius = Math.max(0, d / 2 - stroke / 2);
        arc.set(cx - radius, cy - radius, cx + radius, cy + radius);
        // The wash fades out inside the view, so its edge never shows.
        washRadius = Math.min(1.6f * d, Math.min(cx, cy));
        dash = new DashPathEffect(new float[]{dp(wide ? 10 : 7), dp(wide ? 8 : 6)}, 0);
        float tickOuter = radius - stroke / 2 - dp(6), tickInner = tickOuter - dp(6);
        bezel = tickInner - dp(8);
        ticks = new float[wide ? TICKS * 4 : 0];
        for (int i = 0; i < ticks.length / 4; i++) {
            double a = Math.toRadians(START + SWEEP * i / (TICKS - 1));
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            ticks[i * 4] = cx + tickInner * cos;
            ticks[i * 4 + 1] = cy + tickInner * sin;
            ticks[i * 4 + 2] = cx + tickOuter * cos;
            ticks[i * 4 + 3] = cy + tickOuter * sin;
        }
        washColor = 0;
        updateWash();
    }

    private void updateWash() {
        int c = color(state);
        if (c == washColor || washRadius <= 0) return;
        washColor = c;
        wash.setShader(new RadialGradient(cx, cy, washRadius, (c & 0x00FFFFFF) | 0x14000000, c & 0x00FFFFFF,
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        if (radius <= 0) return;
        if (!dim) c.drawCircle(cx, cy, washRadius, wash);
        paint.setPathEffect(null);
        paint.setStrokeCap(Paint.Cap.ROUND);
        if (wide) {
            paint.setColor(0x24FFFFFF);
            paint.setStrokeWidth(dp(2));
            c.drawLines(ticks, paint);
            paint.setColor(0x14FFFFFF);
            paint.setStrokeWidth(dp(1));
            c.drawCircle(cx, cy, bezel, paint);
        }
        paint.setColor(Ui.TRACK);
        paint.setStrokeWidth(stroke);
        c.drawArc(arc, START, SWEEP, false, paint);

        if (state == AssumedState.UNKNOWN) {
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setPathEffect(dash);
            drawArc(c, 225, 90, stroke, color, glow);
            paint.setPathEffect(null);
        } else {
            // The base line and the needle dot are what ON shows; OFF's full arc covers them.
            paint.setColor(Ui.OFF_STEEL);
            paint.setStrokeWidth(dp(2));
            c.drawArc(arc, START, SWEEP, false, paint);
            if (!dim) {
                paint.setColor(Ui.OFF_STEEL);
                paint.setAlpha(GLOW_ALPHA[0]);
                paint.setStrokeWidth(dp(10));
                c.drawArc(arc, START, SWEEP, false, paint);
            }
            paint.setColor(color);
            paint.setStrokeWidth(stroke);
            c.drawArc(arc, START, 6, false, paint);
            if (progress > 0) drawArc(c, START, SWEEP * progress, stroke, color, glow);
        }
        if (ripple >= 0) {
            float r = radius + stroke / 2 + dp(14) * ripple;
            outer.set(cx - r, cy - r, cx + r, cy + r);
            paint.setColor(color);
            paint.setAlpha(Math.round(0x66 * (1 - ripple)));
            paint.setStrokeWidth(dp(2));
            c.drawOval(outer, paint);
        }
        if (hold > 0) {
            float r = radius + stroke / 2 + dp(wide ? 9 : 5);
            outer.set(cx - r, cy - r, cx + r, cy + r);
            paint.setColor(Ui.TEXT);
            paint.setStrokeWidth(dp(3));
            c.drawArc(outer, START, SWEEP * hold, false, paint);
        }
    }

    /** The arc over its glow: the same arc drawn wider and fainter underneath, no blur. */
    private void drawArc(Canvas c, float start, float sweep, float width, int col, float glow) {
        if (!dim) {
            for (int i = wide ? 0 : 1; i < GLOW_ALPHA.length; i++) {
                paint.setColor(col);
                paint.setAlpha(Math.min(255, Math.round(GLOW_ALPHA[i] * glow)));
                paint.setStrokeWidth(width + dp(GLOW_EXTRA_DP[i]));
                c.drawArc(arc, start, sweep, false, paint);
            }
        }
        paint.setColor(col);
        paint.setStrokeWidth(width);
        c.drawArc(arc, start, sweep, false, paint);
    }

    private float dp(float v) {
        return v * density;
    }
}
