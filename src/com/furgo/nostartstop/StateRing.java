package com.furgo.nostartstop;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.LinearInterpolator;

/**
 * The stop-start symbol, large, on a soft glow in the state's colour: the "A" in a circular arrow, struck through for
 * OFF (green), plain for ON (white), a dashed ring with "?" for UNKNOWN (amber). The words are TextViews beside it.
 * Touch and hold for HOLD_MS switches, through the same path as the button; a thin circle fills around the symbol
 * while it is held. No animator runs while idle.
 */
final class StateRing extends View {
    static final long HOLD_MS = 700;
    /** The glow's paint alpha at rest; a pulse doubles it. */
    private static final int WASH_ALPHA = 128;

    interface Listener {
        /** The symbol was held for HOLD_MS, or its accessibility action ran. */
        void onHeld();
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wash = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrow = new Path();
    private final RectF arc = new RectF();
    private final RectF outer = new RectF();
    private final float density;
    private DashPathEffect dash;
    private float maxSize;
    private float cx, cy, size, washRadius;

    private int state = AssumedState.UNKNOWN;
    private int from = -1;          // the state fading out during a crossfade, or -1
    private int fromColor;
    private float fade = 1;         // 0..1: how far the new symbol has faded in
    private int color = Ui.OFF_STEEL;
    private int washColor;
    private boolean dim;
    private float glow = 1;
    private float ripple = -1;      // 0..1 while the confirmation circle expands
    private float hold;             // 0..1 while the symbol is held
    private ValueAnimator anim;
    private ValueAnimator holdAnim; // its own, so a redraw of the screen mid-hold does not end it
    private Listener listener;
    private boolean holding;
    private final ArgbEvaluator argb = new ArgbEvaluator();

    private final Runnable held = new Runnable() {
        @Override
        public void run() {
            endHold();
            if (!isEnabled()) return;
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (listener != null) listener.onHeld();
        }
    };

    StateRing(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        setWide(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setFocusable(true);
        // An overlay from another app must not be able to hold the symbol for the user.
        setFilterTouchesWhenObscured(true);
    }

    void setListener(Listener l) {
        listener = l;
    }

    /** Wide: a 180 dp symbol. Narrow: 120 dp. */
    void setWide(boolean w) {
        maxSize = dp(w ? 180 : 120);
        if (getWidth() > 0) onSizeChanged(getWidth(), getHeight(), 0, 0);
        invalidate();
    }

    /** The instrument cluster's colours: a green A while stop-start is on, an amber struck-through A while off. */
    static int color(int state) {
        return state == AssumedState.OFF ? Ui.WARN : state == AssumedState.ON ? Ui.ACCENT : Ui.OFF_STEEL;
    }

    /** Shows the state at once, in its colour or in tint when that is not 0. */
    void show(int state, int tint) {
        stop();
        this.state = state;
        from = -1;
        fade = 1;
        color = tint != 0 ? tint : color(state);
        glow = 1;
        ripple = -1;
        updateWash();
        invalidate();
    }

    /**
     * Moves to a new state: the old symbol fades out as the new one fades in, the colour in 320 ms (to tint when not
     * 0). pulse: the glow brightens once, after a switch was sent. confirm: a thin circle expands and fades, when the
     * car confirmed the state.
     */
    void transition(int to, int tint, boolean pulse, boolean confirm) {
        stop();
        final int startColor = color, endColor = tint != 0 ? tint : color(to);
        final boolean flare = pulse, rings = confirm, cross = to != state;
        if (!Motion.on(getContext())) {
            show(to, tint);
            return;
        }
        if (cross) {
            from = state;
            fromColor = color;
            fade = 0;
        }
        state = to;
        updateWash();
        final long total = Math.max(rings ? 600 : 320, flare ? 700 : 0);
        play(total, new Step() {
            @Override
            public void at(float t) {
                color = (Integer) argb.evaluate(Math.min(1, t / 320), startColor, endColor);
                if (cross) fade = Math.min(1, t / 320);
                if (fade >= 1) from = -1;
                glow = !flare ? 1 : t < 240 ? 1 + t / 240 : t < 700 ? 2 - (t - 240) / 460 : 1;
                ripple = rings && t < 600 ? t / 600 : -1;
            }
        });
    }

    /** Only the colour: to tint, or back to the state's colour when tint is 0. */
    void tint(int tint, long ms) {
        stop();
        final int startColor = color, endColor = tint != 0 ? tint : color(state);
        if (startColor == endColor) return;
        if (!Motion.on(getContext())) {
            color = endColor;
            invalidate();
            return;
        }
        final float span = ms;
        play(ms, new Step() {
            @Override
            public void at(float t) {
                color = (Integer) argb.evaluate(Math.min(1, t / span), startColor, endColor);
            }
        });
    }

    private interface Step {
        void at(float ms);
    }

    /** Runs step over total ms of unscaled time; the system scales the real duration. */
    private ValueAnimator animate(final long total, final Step step) {
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(total);
        a.setInterpolator(new LinearInterpolator());
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator v) {
                step.at(v.getAnimatedFraction() * total);
                invalidate();
            }
        });
        a.start();
        return a;
    }

    private void play(long total, Step step) {
        anim = animate(total, step);
    }

    /** Ends the running state animation at its end values. The hold is not touched. */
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
    public void setEnabled(boolean enabled) {
        if (!enabled) endHold();
        super.setEnabled(enabled);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float dx = e.getX() - cx, dy = e.getY() - cy, r = size / 2 + dp(16);
        boolean inside = dx * dx + dy * dy <= r * r;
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
        holding = true;
        // The timer decides, never the animation: at animator scale 0 an animation ends at once.
        postDelayed(held, HOLD_MS);
        if (!Motion.on(getContext())) return;
        holdAnim = animate(HOLD_MS, new Step() {
            @Override
            public void at(float t) {
                hold = holding ? t / HOLD_MS : 0;
            }
        });
    }

    /** Drops a hold in progress, so nothing is sent once the screen is left or covered. */
    void cancelHold() {
        endHold();
    }

    private void endHold() {
        removeCallbacks(held);
        holding = false;
        ValueAnimator a = holdAnim;
        holdAnim = null;
        if (a != null) a.cancel();
        if (hold == 0) return;
        hold = 0;
        invalidate();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (!isEnabled()) return;
        info.setLongClickable(true);
        info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                Tr.t("Switch stop-start")));
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK) {
            if (!isEnabled()) return false;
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
        cx = w / 2f;
        cy = h / 2f;
        size = Math.max(0, Math.min(maxSize, Math.min(w, h) - dp(40)));
        float r = size * 0.42f;
        arc.set(cx - r, cy - r, cx + r, cy + r);
        dash = new DashPathEffect(new float[]{size * 0.14f, size * 0.1f}, 0);
        // The arrowhead at the end of the circular arrow, at 225 degrees.
        double end = Math.toRadians(225);
        float px = cx + r * (float) Math.cos(end), py = cy + r * (float) Math.sin(end);
        float tx = -(float) Math.sin(end), ty = (float) Math.cos(end), nx = ty, ny = -tx;
        float len = size * 0.22f, half = size * 0.15f;
        arrow.reset();
        arrow.moveTo(px + tx * len, py + ty * len);
        arrow.lineTo(px + nx * half, py + ny * half);
        arrow.lineTo(px - nx * half, py - ny * half);
        arrow.close();
        // The glow fades out inside the view, so its edge never shows.
        washRadius = Math.min(cx, cy);
        washColor = 0;
        updateWash();
    }

    private void updateWash() {
        int c = color(state);
        if (c == washColor || washRadius <= 0) return;
        washColor = c;
        wash.setShader(new RadialGradient(cx, cy, washRadius, (c & 0x00FFFFFF) | 0x28000000, c & 0x00FFFFFF,
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        if (size <= 0) return;
        if (!dim) {
            wash.setAlpha(Math.min(255, Math.round(WASH_ALPHA * glow)));
            c.drawCircle(cx, cy, washRadius, wash);
        }
        if (from >= 0) symbol(c, from, fromColor, 1 - fade);
        symbol(c, state, color, fade);
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.STROKE);
        if (ripple >= 0) {
            float r = size / 2 + dp(14) * ripple;
            paint.setColor(color);
            paint.setAlpha(Math.round(0x66 * (1 - ripple)));
            paint.setStrokeWidth(dp(2));
            c.drawCircle(cx, cy, r, paint);
        }
        if (hold > 0) {
            float r = size / 2 + dp(10);
            outer.set(cx - r, cy - r, cx + r, cy + r);
            paint.setColor(Ui.TEXT);
            paint.setStrokeWidth(dp(3));
            paint.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(outer, -90, 360 * hold, false, paint);
        }
    }

    /** The symbol of one state at this opacity. */
    private void symbol(Canvas c, int s, int col, float alpha) {
        if (alpha <= 0) return;
        int a = Math.round(255 * alpha);
        float u = size, sw = u * 0.07f;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setPathEffect(null);
        paint.setColor(col);
        paint.setAlpha(a);
        if (s == AssumedState.UNKNOWN) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(sw);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setPathEffect(dash);
            c.drawCircle(cx, cy, u / 2 - sw, paint);
            paint.setPathEffect(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(u * 0.5f);
            c.drawText("?", cx, cy + u * 0.18f, paint);
            return;
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(sw);
        c.drawArc(arc, 300, 285, false, paint);
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        paint.setStrokeWidth(sw * 0.4f);
        c.drawPath(arrow, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(u * 0.56f);
        c.drawText("A", cx, cy + u * 0.2f, paint);
        if (s == AssumedState.OFF) {
            // The strike, with a gap in the background colour on each side so it reads over the "A".
            float d = u * 0.43f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(sw * 1.6f);
            paint.setColor(Ui.BG_TOP);
            paint.setAlpha(a);
            c.drawLine(cx - d, cy + d * 0.55f, cx + d, cy - d * 0.55f, paint);
            paint.setStrokeWidth(sw * 0.9f);
            paint.setColor(col);
            paint.setAlpha(a);
            c.drawLine(cx - d, cy + d * 0.55f, cx + d, cy - d * 0.55f, paint);
        }
    }

    private float dp(float v) {
        return v * density;
    }
}
