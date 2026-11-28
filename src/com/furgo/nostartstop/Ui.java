package com.furgo.nostartstop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/** The colours, type and drawn surfaces every screen shares: a dim car dashboard where colour means state. */
final class Ui {
    static final int BG_TOP = 0xFF0E141C, BG_BOTTOM = 0xFF080B10;
    static final int CARD_TOP = 0xFF1A212C, CARD_BOTTOM = 0xFF121820, CARD_EDGE = 0xFF2A3341;
    static final int TEXT = 0xFFEAEFF5;
    static final int MUTED = 0xFF8792A2;
    static final int REASON = 0xFFC9CFDB;
    static final int ACCENT = 0xFF35D6A0;   // stop-start off, link up, command answered
    static final int WARN = 0xFFFFB02E;     // unknown, no answer, nothing sent
    static final int LINK_BAD = 0xFFFF6B5E;
    static final int TRACK = 0xFF1E2733;
    static final int OFF_STEEL = 0xFFC8D2E0;
    static final int DISABLED_TEXT = 0xFF8A93A6;
    static final int NEUTRAL_PRESSED = 0xFF2B3544;
    static final int LINE = 0x14FFFFFF;
    static final int PRESSED_TINT = 0x1AFFFFFF;
    static final int WARN_FILL = 0x1FFFB02E, WARN_STROKE = 0x66FFB02E;
    static final int BAD_FILL = 0x1FFF6B5E, BAD_STROKE = 0x66FF6B5E;
    static final int SELECTED_FILL = 0x0F35D6A0;
    /** Below this width (split screen) a screen is one scrolling column. */
    static final int NARROW_DP = 900;

    private static final int PRIMARY_TOP = 0xFF1F8F6C, PRIMARY_BOTTOM = 0xFF156B50, PRIMARY_PRESSED = 0xFF25A07A;
    private static final int NEUTRAL_TOP = 0xFF232C39, NEUTRAL_BOTTOM = 0xFF19202A;
    private static final int SHADOW = 0x66000000;
    private static final int SHADOW_DP = 4;

    private Ui() {
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static Typeface medium() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    static Typeface condensedBold() {
        return Typeface.create("sans-serif-condensed", Typeface.BOLD);
    }

    static TextView text(Context c, String s, float sp, int color, Typeface face) {
        TextView v = new TextView(c);
        v.setText(s);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        v.setTextColor(color);
        v.setTypeface(face);
        return v;
    }

    static TextView body(Context c, String s, float sp, int color) {
        return text(c, s, sp, color, Typeface.DEFAULT);
    }

    /** A small caps label above a group. */
    static TextView overline(Context c, String s) {
        TextView t = text(c, s, 12, REASON, medium());
        t.setLetterSpacing(0.14f);
        return t;
    }

    static Drawable page() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG_TOP, BG_BOTTOM});
    }

    static GradientDrawable shape(Context c, int fill, float radiusDp, float strokeDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), stroke);
        return d;
    }

    private static GradientDrawable gradient(Context c, int top, int bottom, float radiusDp, float strokeDp, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        d.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), stroke);
        return d;
    }

    /** A surface with a shadow 4 dp below it, so the view needs 4 dp more bottom padding than it shows. */
    private static LayerDrawable raised(Context c, Drawable surface, float radiusDp) {
        GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{LINE, 0x00FFFFFF, 0x00FFFFFF});
        sheen.setCornerRadius(dp(c, radiusDp));
        LayerDrawable d = new LayerDrawable(new Drawable[]{shape(c, SHADOW, radiusDp, 0, 0), surface, sheen});
        int s = dp(c, SHADOW_DP);
        d.setLayerInset(0, 0, s, 0, 0);
        d.setLayerInset(1, 0, 0, 0, s);
        d.setLayerInset(2, dp(c, 1), dp(c, 1), dp(c, 1), s + dp(c, 1));
        return d;
    }

    static int shadowDp() {
        return SHADOW_DP;
    }

    static Drawable card(Context c) {
        return raised(c, gradient(c, CARD_TOP, CARD_BOTTOM, 16, 1, CARD_EDGE), 16);
    }

    /** A card with this edge, for a selected or flashed row. */
    static Drawable card(Context c, int fill, float strokeDp, int edge) {
        GradientDrawable g = fill == 0 ? gradient(c, CARD_TOP, CARD_BOTTOM, 16, strokeDp, edge)
                : shape(c, fill, 16, strokeDp, edge);
        return raised(c, g, 16);
    }

    static StateListDrawable pressableCard(Context c) {
        return pressed(raised(c, gradient(c, NEUTRAL_PRESSED, CARD_BOTTOM, 16, 1, CARD_EDGE), 16), card(c));
    }

    static StateListDrawable primary(Context c) {
        return pressed(raised(c, gradient(c, PRIMARY_PRESSED, PRIMARY_BOTTOM, 14, 0, 0), 14),
                raised(c, gradient(c, PRIMARY_TOP, PRIMARY_BOTTOM, 14, 0, 0), 14));
    }

    static StateListDrawable neutral(Context c) {
        return pressed(raised(c, gradient(c, NEUTRAL_PRESSED, NEUTRAL_BOTTOM, 14, 1, CARD_EDGE), 14),
                raised(c, gradient(c, NEUTRAL_TOP, NEUTRAL_BOTTOM, 14, 1, CARD_EDGE), 14));
    }

    /** A neutral button with an edge in a state's colour. */
    static StateListDrawable outlined(Context c, int edge) {
        return pressed(raised(c, gradient(c, NEUTRAL_PRESSED, NEUTRAL_BOTTOM, 14, 2, edge), 14),
                raised(c, gradient(c, NEUTRAL_TOP, NEUTRAL_BOTTOM, 14, 2, edge), 14));
    }

    /** A control that cannot be used now: flat, with a dashed edge. */
    static Drawable dashed(Context c) {
        GradientDrawable d = shape(c, 0, 14, 0, 0);
        d.setStroke(dp(c, 2), 0xFF39414F, dp(c, 6), dp(c, 5));
        return d;
    }

    static Drawable panel(Context c, boolean red) {
        return shape(c, red ? BAD_FILL : WARN_FILL, 14, 1, red ? BAD_STROKE : WARN_STROKE);
    }

    /** Transparent, with a light fill while pressed: text links and icon buttons. */
    static StateListDrawable ghost(Context c, boolean round) {
        GradientDrawable p = shape(c, PRESSED_TINT, 12, 0, 0);
        if (round) p.setShape(GradientDrawable.OVAL);
        return pressed(p, shape(c, 0, 12, 0, 0));
    }

    static Drawable chip(Context c, int fill, int edge) {
        return shape(c, fill, 8, edge != 0 ? 1 : 0, edge);
    }

    private static StateListDrawable pressed(Drawable down, Drawable up) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, down);
        s.addState(new int[]{}, up);
        return s;
    }

    /** A 1 dp rule. */
    static View line(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        return v;
    }

    /** Lays its children out no wider than maxPx. */
    static final class MaxWidth extends FrameLayout {
        private final int maxPx;

        MaxWidth(Context c, int maxPx) {
            super(c);
            this.maxPx = maxPx;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int w = MeasureSpec.getSize(widthSpec);
            if (w > maxPx) widthSpec = MeasureSpec.makeMeasureSpec(maxPx, MeasureSpec.getMode(widthSpec));
            super.onMeasure(widthSpec, heightSpec);
        }
    }

    /** A drawn on/off switch: a 52 x 30 dp track and a 24 dp thumb. */
    static final class Switch extends View {
        private static final int OFF_TRACK = 0xFF2B3544;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF track = new RectF();
        private float position;   // 0 off, 1 on
        private boolean on;
        private android.animation.ValueAnimator slide;

        Switch(Context c) {
            super(c);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setOn(boolean on, boolean animate) {
            if (on == this.on && slide == null) {
                if (position != (on ? 1 : 0)) {
                    position = on ? 1 : 0;
                    invalidate();
                }
                return;
            }
            this.on = on;
            if (slide != null) slide.cancel();
            slide = null;
            float to = on ? 1 : 0;
            if (!animate || !Motion.on(getContext()) || !isAttachedToWindow()) {
                position = to;
                invalidate();
                return;
            }
            slide = android.animation.ValueAnimator.ofFloat(position, to);
            slide.setDuration(140);
            slide.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator a) {
                    position = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            slide.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator a) {
                    if (slide == a) slide = null;
                }
            });
            slide.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (slide != null) slide.end();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            track.set(0, 0, w, h);
            paint.setColor(blend(OFF_TRACK, ACCENT, position));
            c.drawRoundRect(track, h / 2, h / 2, paint);
            float r = h * 0.4f, inset = h / 2;
            paint.setColor(blend(MUTED, TEXT, position));
            c.drawCircle(inset + (w - 2 * inset) * position, h / 2, r, paint);
        }

        private static int blend(int a, int b, float t) {
            int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
            int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
            return 0xFF000000 | Math.round(ar + (br - ar) * t) << 16 | Math.round(ag + (bg - ag) * t) << 8
                    | Math.round(ab + (bb - ab) * t);
        }
    }
}
