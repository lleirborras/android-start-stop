package com.furgo.nostartstop;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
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

    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final int SOFT_TEXT = Ui.REASON;
    private static final int ACCENT = Ui.ACCENT;
    private static final int WARN = Ui.WARN;
    private static final int OFF_EDGE = 0xFF5B6678;

    private float density;
    private boolean narrow;
    private boolean beta;
    private String detection;
    private String selected;
    private String[] choices;
    private final List<View> cards = new ArrayList<View>();
    private final List<Radio> dots = new ArrayList<Radio>();
    private final List<String> cardChoices = new ArrayList<String>();
    private TextView banner;
    private TextView confirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        narrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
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
        header.setMinimumHeight(dp(56));
        TextView title = Ui.text(this, Tr.t("YOUR CAR"), narrow ? 16 : 20, TEXT, Ui.medium());
        title.setLetterSpacing(0.12f);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = Ui.text(this, Tr.t("Close"), 16, TEXT, Ui.medium());
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(24), 0, dp(24), dp(Ui.shadowDp()));
        close.setBackgroundDrawable(Ui.neutral(this));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(-2, dp(48 + Ui.shadowDp())));
        page.addView(header, new LinearLayout.LayoutParams(-1, -2));

        TextView reports = Ui.text(this, CarSetup.detectionLabel(detection), 18, TEXT, Ui.medium());
        reports.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams reportsLp = new LinearLayout.LayoutParams(-1, -2);
        reportsLp.topMargin = dp(8);
        page.addView(reports, reportsLp);
        String reason = askReason();
        // The 720 px head unit has little height: the reason to ask again replaces the general hint.
        TextView hint = Ui.body(this, reason != null ? reason
                : Tr.t("Pick your CAN box. Nothing is sent to the car until you confirm."), 16, reason != null ? WARN : SOFT_TEXT);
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
            addGroup(page, Tr.t("TESTED"));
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

        banner = Ui.body(this, "", narrow ? 16 : 18, TEXT);
        banner.setLineSpacing(0, 1.1f);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(16), dp(8), dp(16), dp(8));
        // The amber panel of the main screen: only "Use anyway" beside it is a button.
        banner.setBackgroundDrawable(Ui.panel(this, false));
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(-1, -2);
        bannerLp.leftMargin = side;
        bannerLp.rightMargin = side;
        bannerLp.topMargin = dp(8);

        // Below the scrolling part, so the buttons stay on screen however many choices there are.
        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(side, dp(8), side, dp(16));
        confirm = Ui.text(this, "", 20, TEXT, Ui.medium());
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
        buttons.addView(confirm, new LinearLayout.LayoutParams(0, dp(64 + Ui.shadowDp()), 1f));
        TextView notNow = Ui.text(this, getIntent().getBooleanExtra(EXTRA_CHANGE, false) ? Tr.t("Cancel") : Tr.t("Not now"), 20,
                SOFT_TEXT, Ui.medium());
        notNow.setGravity(Gravity.CENTER);
        notNow.setPadding(dp(32), 0, dp(32), dp(Ui.shadowDp()));
        notNow.setBackgroundDrawable(Ui.neutral(this));
        notNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout.LayoutParams notNowLp = new LinearLayout.LayoutParams(-2, dp(64 + Ui.shadowDp()));
        notNowLp.leftMargin = dp(12);
        buttons.addView(notNow, notNowLp);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundDrawable(Ui.page());
        // Drops taps while another app's window covers this one, so an overlay cannot confirm a CAN box.
        root.setFilterTouchesWhenObscured(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        if (narrow) root.addView(banner, bannerLp);
        root.addView(buttons, new LinearLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != narrow) {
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
        String why = CarSetup.whyShown(detection, stored, confirmed, beta);
        return why == null ? null : Tr.t("Asking again: {0}.", why);
    }

    private void addUntested(LinearLayout page, List<String> untested) {
        addGroup(page, Tr.t("BETA · UNTESTED"));
        TextView note = Ui.body(this, Tr.t("Untested. May do nothing, or something else in the car."), 14, MUTED);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(2);
        page.addView(note, lp);
        addGrid(page, untested.toArray(new String[0]), 72);
    }

    private void addGroup(LinearLayout page, String name) {
        TextView t = Ui.overline(this, name);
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

    /** A radio dot, a drawn check when selected, the title and the sub-line, and the chips below them on the right. */
    private View choiceCard(final String choice, int minDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12 + Ui.shadowDp()));
        card.setMinimumHeight(dp(minDp + Ui.shadowDp()));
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
        Radio dot = new Radio(this);
        top.addView(dot, new LinearLayout.LayoutParams(dp(28), dp(28)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(Ui.text(this, CarSetup.choiceTitle(choice), 20, TEXT, Ui.medium()));
        String sub = CarSetup.choiceSub(choice);
        if (!sub.isEmpty()) words.addView(Ui.body(this, sub, 14, MUTED));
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
        String shown = Tr.t(label);
        TextView chip = Ui.text(this, shown, 12, color, Ui.medium());
        chip.setLetterSpacing(0.06f);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(10), 0, dp(10), 0);
        chip.setBackgroundDrawable(Ui.chip(this, fill, edge));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(24));
        if (chips.getChildCount() > 0) lp.leftMargin = dp(8);
        chip.setContentDescription(Tr.t("Tag: {0}", shown.toLowerCase(Locale.ROOT)));
        chips.addView(chip, lp);
    }

    /** Restyles the cards, the mismatch banner and Confirm in place, so a tap keeps the scroll position. */
    private void render() {
        for (int i = 0; i < cards.size(); i++) {
            String c = cardChoices.get(i);
            boolean on = c.equals(selected);
            int edge = CarSetup.beta(c) ? WARN : ACCENT;
            // Selected: a 2 dp edge and a 6% fill, green, or amber for an untested box.
            cards.get(i).setBackgroundDrawable(!on ? Ui.pressableCard(this)
                    : Ui.card(this, (edge & 0x00FFFFFF) | 0x0F000000, 2, edge));
            cards.get(i).setContentDescription(CarSetup.choiceTitle(c) + ". " + (on ? Tr.t("Selected.") : Tr.t("Not selected."))
                    + (CarSetup.PSA_RAISE.equals(c) ? " " + Tr.t("Tested.") : CarSetup.beta(c) ? " " + Tr.t("Untested.") : "")
                    + (CarSetup.matches(detection, c) ? " " + Tr.t("Matches this head unit.") : ""));
            dots.get(i).set(on, edge);
        }
        String warning = CarSetup.mismatch(detection, selected);
        banner.setVisibility(warning == null ? View.GONE : View.VISIBLE);
        if (warning != null) {
            // Short: the head unit's setting is in the line at the top, and the height is scarce.
            banner.setText(Tr.t("Not what this head unit reports ({0}). It may do nothing, or something else in the car.",
                    CarSetup.detectionShown(detection)));
        }
        if (!narrow) {
            // Beside the warning, "Use anyway" only needs its own width.
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) confirm.getLayoutParams();
            lp.width = warning == null ? 0 : LinearLayout.LayoutParams.WRAP_CONTENT;
            lp.weight = warning == null ? 1f : 0f;
            confirm.setPadding(warning == null ? 0 : dp(40), 0, warning == null ? 0 : dp(40), dp(Ui.shadowDp()));
            confirm.setLayoutParams(lp);
        } else {
            confirm.setPadding(0, 0, 0, dp(Ui.shadowDp()));
        }
        confirm.setEnabled(selected != null);
        confirm.setText(CarSetup.confirmLabel(selected, warning));
        if (selected == null) {
            confirm.setTextColor(MUTED);
            confirm.setBackgroundDrawable(Ui.neutral(this));
        } else if (warning != null) {
            // Tapping it is the confirmation: the banner above says what may happen.
            confirm.setTextColor(WARN);
            confirm.setBackgroundDrawable(Ui.outlined(this, WARN));
        } else {
            confirm.setTextColor(TEXT);
            confirm.setBackgroundDrawable(Ui.primary(this));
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

    /** The choice's dot: a ring, or filled in the edge's colour with a check when selected. */
    private static final class Radio extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();
        private boolean on;
        private int color;

        Radio(Context c) {
            super(c);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean on, int color) {
            this.on = on;
            this.color = color;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            float u = Math.min(w, h);
            check.reset();
            check.moveTo(w / 2f - u * 0.22f, h / 2f + u * 0.02f);
            check.lineTo(w / 2f - u * 0.05f, h / 2f + u * 0.18f);
            check.lineTo(w / 2f + u * 0.24f, h / 2f - u * 0.16f);
        }

        @Override
        protected void onDraw(Canvas c) {
            float u = Math.min(getWidth(), getHeight()), cx = getWidth() / 2f, cy = getHeight() / 2f;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            if (!on) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(u * 0.08f);
                paint.setColor(OFF_EDGE);
                c.drawCircle(cx, cy, u / 2 - u * 0.06f, paint);
                return;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            c.drawCircle(cx, cy, u / 2, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(u * 0.12f);
            paint.setColor(Ui.BG_BOTTOM);
            c.drawPath(check, paint);
        }
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
