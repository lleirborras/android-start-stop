package com.furgo.nostartstop;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Asks which car this is. Nothing is sent to the car before a choice is confirmed here, see {@link CarSetup}. */
public class SetupActivity extends Activity {
    /** Opened from Settings to change a confirmed choice: "Not now" reads "Cancel". */
    static final String EXTRA_CHANGE = "change";

    private static final int BG = 0xFF0B0E13;
    private static final int CARD = 0xFF151A22;
    private static final int CARD_EDGE = 0xFF232A35;
    private static final int CHOICE_EDGE = 0xFF2A3140;
    private static final int TEXT = 0xFFEAEFF5;
    private static final int MUTED = 0xFF8792A2;
    private static final int SOFT_TEXT = 0xFFC9CFDB;
    private static final int ACCENT = 0xFF35D6A0;
    private static final int WARN = 0xFFFFB02E;
    private static final int PRIMARY = 0xFF187A5A;
    private static final int PRIMARY_PRESSED = 0xFF1F8F6C;
    private static final int NEUTRAL = 0xFF1D2430;
    private static final int NEUTRAL_PRESSED = 0xFF2B3544;
    private static final int OFF_EDGE = 0xFF5B6678;
    private static final int NARROW_DP = 900;

    private float density;
    private boolean narrow;
    private boolean beta;
    private String detection;
    private String selected;
    private String[] choices;
    private final List<View> cards = new ArrayList<View>();
    private final List<View> dots = new ArrayList<View>();
    private final List<String> cardChoices = new ArrayList<String>();
    private TextView banner;
    private TextView confirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        narrow = getResources().getConfiguration().screenWidthDp < NARROW_DP;
        detection = DeviceWatch.carDetection(this);
        beta = CanBox.betaBuild(this);
        choices = CarSetup.choices(detection, beta);
        String stored = Prefs.setupChoice(this);
        // The suggestion never picks "not listed"; a confirmed "not listed" stays selected when changing it.
        selected = CarSetup.decide(detection, stored, Prefs.setupDetection(this), beta) == CarSetup.REFUSE ? stored
                : CarSetup.suggestion(detection, stored, beta);
        setContentView(build());
    }

    private View build() {
        cards.clear();
        dots.clear();
        cardChoices.clear();
        int side = dp(narrow ? 16 : 32);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(side, dp(8), side, dp(16));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(44));
        TextView title = text("YOUR CAR", 22, TEXT, true);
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
        page.addView(header, new LinearLayout.LayoutParams(-1, -2));

        TextView reports = text(CarSetup.detectionLabel(detection), 18, TEXT, true);
        reports.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams reportsLp = new LinearLayout.LayoutParams(-1, -2);
        reportsLp.topMargin = dp(8);
        page.addView(reports, reportsLp);
        String reason = askReason();
        // The 720 px head unit has little height: the reason to ask again replaces the general hint.
        TextView hint = text(reason != null ? reason : "Pick your CAN box. Nothing is sent to the car until you confirm.",
                16, reason != null ? WARN : MUTED, false);
        hint.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(4);
        page.addView(hint, hintLp);

        if (choices.length <= 2) {
            addGrid(page, choices, 80);
        } else {
            List<String> tested = new ArrayList<String>(), untested = new ArrayList<String>();
            for (String c : choices) {
                if (!CarSetup.NOT_LISTED.equals(c)) (CarSetup.beta(c) ? untested : tested).add(c);
            }
            // The group of the card that matches the head unit goes first, so that card stays first.
            boolean untestedFirst = CarSetup.beta(choices[0]);
            if (untestedFirst) addUntested(page, untested);
            addGroup(page, "TESTED");
            addGrid(page, tested.toArray(new String[0]), 72);
            if (!untestedFirst) addUntested(page, untested);
            LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-1, dp(12));
            page.addView(new View(this), gap);
            addGrid(page, new String[]{CarSetup.NOT_LISTED}, 72);
        }

        final ScrollView scroll = new ScrollView(this);
        scroll.addView(page, new FrameLayout.LayoutParams(-1, -2));
        scroll.post(new Runnable() {
            @Override
            public void run() {
                // A preselected card further down, such as the last pick in another group, is brought into view.
                int i = cardChoices.indexOf(selected);
                if (i < 0) return;
                View card = cards.get(i);
                android.graphics.Rect r = new android.graphics.Rect();
                card.getDrawingRect(r);
                scroll.offsetDescendantRectToMyCoords(card, r);
                if (r.bottom > scroll.getHeight()) scroll.scrollTo(0, r.top - dp(8));
            }
        });

        banner = text("", narrow ? 16 : 18, narrow ? TEXT : SOFT_TEXT, false);
        banner.setLineSpacing(0, 1.1f);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (narrow) {
            banner.setBackgroundDrawable(shape(CARD, 16, 1, WARN));
        } else {
            // Plain text with an amber rule on its left: only "Use anyway" beside it is a button.
            LayerDrawable rule = new LayerDrawable(new Drawable[]{new ColorDrawable(WARN), new ColorDrawable(BG)});
            rule.setLayerInset(1, dp(3), 0, 0, 0);
            banner.setBackgroundDrawable(rule);
        }
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(-1, -2);
        bannerLp.leftMargin = side;
        bannerLp.rightMargin = side;
        bannerLp.topMargin = dp(8);

        // Below the scrolling part, so the buttons stay on screen however many choices there are.
        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(side, dp(8), side, dp(16));
        confirm = text("", 20, TEXT, true);
        confirm.setGravity(Gravity.CENTER);
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm();
            }
        });
        if (!narrow) {
            // Wide: the warning sits beside "Use anyway", so it costs the list no height.
            LinearLayout.LayoutParams inBar = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            inBar.gravity = Gravity.CENTER_VERTICAL;
            banner.setMinHeight(dp(64));
            inBar.rightMargin = dp(12);
            buttons.addView(banner, inBar);
        }
        buttons.addView(confirm, new LinearLayout.LayoutParams(0, dp(64), 1f));
        TextView notNow = text(getIntent().getBooleanExtra(EXTRA_CHANGE, false) ? "Cancel" : "Not now", 20, SOFT_TEXT,
                true);
        notNow.setGravity(Gravity.CENTER);
        notNow.setPadding(dp(32), 0, dp(32), 0);
        notNow.setBackgroundDrawable(pressable(NEUTRAL, NEUTRAL_PRESSED, 2, CARD_EDGE));
        notNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout.LayoutParams notNowLp = new LinearLayout.LayoutParams(-2, dp(64));
        notNowLp.leftMargin = dp(12);
        buttons.addView(notNow, notNowLp);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        // Drops taps while another app's window covers this one, so an overlay cannot confirm a CAN box.
        root.setFilterTouchesWhenObscured(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        if (narrow) root.addView(banner, bannerLp);
        root.addView(buttons, new LinearLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(NARROW_DP)) != narrow) {
                    narrow = !narrow;
                    redraw();
                }
            }
        });
        render();
        return root;
    }

    /** Why the setup asks again, or null for a first ask. Uses the stored choice, not the one on screen. */
    private String askReason() {
        String stored = Prefs.setupChoice(this), confirmed = Prefs.setupDetection(this);
        if (CarSetup.decide(detection, stored, confirmed, beta) != CarSetup.ASK) return null;
        String why = CarSetup.why(detection, stored, confirmed, beta);
        if (why == null || why.equals("not confirmed")) return null;
        return "Asking again: " + why + ".";
    }

    private void addUntested(LinearLayout page, List<String> untested) {
        addGroup(page, "BETA · UNTESTED");
        TextView note = text("Untested. May do nothing, or something else in the car.", 14, MUTED, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(2);
        page.addView(note, lp);
        addGrid(page, untested.toArray(new String[0]), 72);
    }

    private void addGroup(LinearLayout page, String name) {
        TextView t = text(name, 12, MUTED, true);
        t.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        page.addView(t, lp);
    }

    /** Two cards per row on a wide screen, one when narrow. */
    private void addGrid(LinearLayout page, String[] list, int minDp) {
        int perRow = narrow ? 1 : 2;
        for (int i = 0; i < list.length; i += perRow) {
            LinearLayout row = new LinearLayout(this);
            for (int k = 0; k < perRow; k++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
                if (k > 0) lp.leftMargin = dp(12);
                if (i + k < list.length) row.addView(choiceCard(list[i + k], minDp), lp);
                else row.addView(new View(this), lp);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
            rowLp.topMargin = dp(8);
            page.addView(row, rowLp);
        }
    }

    /** A radio dot, the title and the sub-line, and the chips below them on the right. */
    private View choiceCard(final String choice, int minDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.setMinimumHeight(dp(minDp));
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selected = choice;
                render();
            }
        });

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        top.addView(dot, new LinearLayout.LayoutParams(dp(28), dp(28)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(text(CarSetup.choiceTitle(choice), 20, TEXT, true));
        String sub = CarSetup.choiceSub(choice);
        if (!sub.isEmpty()) words.addView(text(sub, 14, MUTED, false));
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, -2, 1f);
        wordsLp.leftMargin = dp(14);
        top.addView(words, wordsLp);
        card.addView(top, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout chips = new LinearLayout(this);
        chips.setGravity(Gravity.RIGHT);
        for (String label : CarSetup.chips(detection, choice)) {
            if (label.startsWith("MATCHES")) addChip(chips, label, ACCENT, 0x3335D6A0, 0);
            else if (label.equals("TESTED")) addChip(chips, label, ACCENT, 0, ACCENT);
            else addChip(chips, label, WARN, 0, WARN);
        }
        if (chips.getChildCount() > 0) {
            LinearLayout.LayoutParams chipsLp = new LinearLayout.LayoutParams(-1, -2);
            chipsLp.topMargin = dp(8);
            card.addView(chips, chipsLp);
        }
        cards.add(card);
        dots.add(dot);
        cardChoices.add(choice);
        return card;
    }

    private void addChip(LinearLayout chips, String label, int color, int fill, int edge) {
        TextView chip = text(label, 11, color, true);
        chip.setLetterSpacing(0.06f);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(10), 0, dp(10), 0);
        chip.setBackgroundDrawable(shape(fill, 12, edge != 0 ? 1 : 0, edge));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(24));
        if (chips.getChildCount() > 0) lp.leftMargin = dp(8);
        chip.setContentDescription("Tag: " + label.toLowerCase(Locale.ROOT));
        chips.addView(chip, lp);
    }

    /** Restyles the cards, the mismatch banner and Confirm in place, so a tap keeps the scroll position. */
    private void render() {
        for (int i = 0; i < cards.size(); i++) {
            String c = cardChoices.get(i);
            boolean on = c.equals(selected);
            int edge = !on ? CHOICE_EDGE : CarSetup.beta(c) ? WARN : ACCENT;
            cards.get(i).setBackgroundDrawable(pressable(CARD, NEUTRAL, on ? 2 : 1, edge));
            cards.get(i).setContentDescription(CarSetup.choiceTitle(c) + (on ? ", selected" : ", not selected")
                    + (CarSetup.PSA_RAISE.equals(c) ? ", tested" : CarSetup.beta(c) ? ", untested" : "")
                    + (CarSetup.matches(detection, c) ? ", matches this head unit" : ""));
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            ring.setStroke(dp(2), on ? edge : OFF_EDGE);
            if (on) {
                GradientDrawable inner = new GradientDrawable();
                inner.setShape(GradientDrawable.OVAL);
                inner.setColor(edge);
                LayerDrawable radio = new LayerDrawable(new Drawable[]{ring, inner});
                radio.setLayerInset(1, dp(7), dp(7), dp(7), dp(7));
                dots.get(i).setBackgroundDrawable(radio);
            } else {
                dots.get(i).setBackgroundDrawable(ring);
            }
        }
        String warning = CarSetup.mismatch(detection, selected);
        banner.setVisibility(warning == null ? View.GONE : View.VISIBLE);
        if (warning != null) {
            // Short: the head unit's setting is in the line at the top, and the height is scarce.
            banner.setText("Not what this head unit reports (" + CarSetup.detectionName(detection) + "). It may do "
                    + "nothing, or something else in the car.");
        }
        if (!narrow) {
            // Beside the warning, "Use anyway" only needs its own width.
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) confirm.getLayoutParams();
            lp.width = warning == null ? 0 : LinearLayout.LayoutParams.WRAP_CONTENT;
            lp.weight = warning == null ? 1f : 0f;
            confirm.setPadding(warning == null ? 0 : dp(40), 0, warning == null ? 0 : dp(40), 0);
            confirm.setLayoutParams(lp);
        }
        confirm.setEnabled(selected != null);
        confirm.setText(CarSetup.confirmLabel(selected, warning));
        if (selected == null) {
            confirm.setTextColor(MUTED);
            confirm.setBackgroundDrawable(pressable(NEUTRAL, NEUTRAL_PRESSED, 2, CARD_EDGE));
        } else if (warning != null) {
            // Tapping it is the confirmation: the banner above says what may happen.
            confirm.setTextColor(WARN);
            confirm.setBackgroundDrawable(pressable(NEUTRAL, NEUTRAL_PRESSED, 2, WARN));
        } else {
            confirm.setTextColor(TEXT);
            confirm.setBackgroundDrawable(pressable(PRIMARY, PRIMARY_PRESSED, 0, CARD_EDGE));
        }
    }

    private void redraw() {
        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) setContentView(build());
            }
        });
    }

    private void confirm() {
        if (selected == null) return;
        Prefs.setSetup(this, selected, detection);
        LogFile.append(this, "car setup: confirmed " + CarSetup.choiceLabel(selected) + " for "
                + CarSetup.detectionName(detection)
                + (CarSetup.mismatch(detection, selected) != null ? ", which it does not match" : ""));
        setResult(RESULT_OK);
        finish();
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

    private StateListDrawable pressable(int normal, int pressed, int strokeDp, int edge) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(pressed, 16, strokeDp, edge));
        s.addState(new int[]{}, shape(normal, 16, strokeDp, edge));
        return s;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
