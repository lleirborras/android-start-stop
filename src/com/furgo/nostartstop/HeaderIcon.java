package com.furgo.nostartstop;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** The icons of the header buttons, drawn in code like the rest of the app: a "?" in a circle, and a gear. */
final class HeaderIcon extends Drawable {
    static final int HELP = 0, SETTINGS = 1;
    private static final int TEETH = 8;

    private final int kind;
    private final int size;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    HeaderIcon(int kind, int color, int sizePx) {
        this.kind = kind;
        this.size = sizePx;
        paint.setColor(color);
        setBounds(0, 0, sizePx, sizePx);
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float cx = b.exactCenterX(), cy = b.exactCenterY(), r = Math.min(b.width(), b.height()) / 2f;
        float stroke = r * 0.18f;
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);
        if (kind == HELP) {
            paint.setStyle(Paint.Style.STROKE);
            c.drawCircle(cx, cy, r - stroke / 2, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setFakeBoldText(true);
            paint.setTextSize(r * 1.25f);
            Paint.FontMetrics m = paint.getFontMetrics();
            c.drawText("?", cx, cy - (m.ascent + m.descent) / 2, paint);
            return;
        }
        // Gear: a ring of square teeth around a circle with a hole.
        Path gear = new Path();
        float outer = r, inner = r * 0.72f;
        double step = 2 * Math.PI / TEETH;
        for (int i = 0; i < TEETH; i++) {
            double a = i * step;
            double half = step * 0.22;
            point(gear, i == 0, cx, cy, inner, a - step / 2 + half);
            point(gear, false, cx, cy, inner, a - half * 1.4);
            point(gear, false, cx, cy, outer, a - half);
            point(gear, false, cx, cy, outer, a + half);
            point(gear, false, cx, cy, inner, a + half * 1.4);
        }
        gear.close();
        gear.addCircle(cx, cy, r * 0.3f, Path.Direction.CCW);
        gear.setFillType(Path.FillType.EVEN_ODD);
        paint.setStyle(Paint.Style.FILL);
        c.drawPath(gear, paint);
    }

    private static void point(Path p, boolean first, float cx, float cy, float radius, double angle) {
        float x = cx + (float) (radius * Math.cos(angle)), y = cy + (float) (radius * Math.sin(angle));
        if (first) p.moveTo(x, y);
        else p.lineTo(x, y);
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
