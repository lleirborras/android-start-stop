package com.furgo.nostartstop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * The stop-start gauge: a 270 degree ring that only draws. The words over it are TextViews. OFF is a full arc with a
 * glow, ON a thin line with a needle dot at its start, UNKNOWN a dashed quarter arc.
 */
final class StateRing extends View {
    private static final float START = 135, SWEEP = 270;
    private static final int TICKS = 28;
    private static final int[] GLOW_ALPHA = {0x10, 0x1A, 0x26};
    private static final float[] GLOW_EXTRA_DP = {24, 16, 8};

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

    StateRing(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        paint.setStyle(Paint.Style.STROKE);
        setWide(true);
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

    /** Shows the state at once. */
    void show(int state) {
        this.state = state;
        color = color(state);
        progress = state == AssumedState.OFF ? 1 : 0;
        updateWash();
        invalidate();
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
            drawArc(c, 225, 90, stroke, color, 1f);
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
            if (progress > 0) drawArc(c, START, SWEEP * progress, stroke, color, 1f);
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
