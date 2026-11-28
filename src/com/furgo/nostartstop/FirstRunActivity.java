package com.furgo.nostartstop;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The guided first start, see {@link FirstRun}. The car step opens the car setup's cards; the automatic step and the
 * diagnostics step write what Settings and the old question write. Left before Done, it shows again next time.
 */
public class FirstRunActivity extends Activity {
    private static final String STATE_INDEX = "index", STATE_AUTO = "auto", STATE_ASKED = "asked";
    private static final int REQUEST_CAR = 1;

    private float density;
    private boolean narrow;
    private int[] steps;
    private int index;
    private boolean automatic;   // the automatic step's switch: as stored, on for a fresh install; stored on Next
    private boolean askedBackground;
    private AlertDialog startDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        narrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
        steps = FirstRun.steps(Telemetry.configured(), Prefs.telemetryAnswered(this));
        automatic = FirstRun.automaticShown(Prefs.applyAtBootStored(this));
        if (savedInstanceState != null) {
            index = Math.min(savedInstanceState.getInt(STATE_INDEX), steps.length - 1);
            automatic = savedInstanceState.getBoolean(STATE_AUTO, automatic);
            askedBackground = savedInstanceState.getBoolean(STATE_ASKED);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(STATE_INDEX, index);
        out.putBoolean(STATE_AUTO, automatic);
        out.putBoolean(STATE_ASKED, askedBackground);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Back from the car setup or Android's notification access screen.
        show();
    }

    @Override
    protected void onDestroy() {
        if (startDialog != null) startDialog.dismiss();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (index > 0) go(index - 1);
        else super.onBackPressed();
    }

    private int step() {
        return steps[index];
    }

    private boolean carConfirmed() {
        return CanBox.setupDecision(this) != CarSetup.ASK;
    }

    private void go(int i) {
        index = i;
        show();
        if (step() == FirstRun.CAR && !carConfirmed()) openCar();
    }

    private void openCar() {
        startActivityForResult(new Intent(this, SetupActivity.class), REQUEST_CAR);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        // Confirmed: on to the next step without another tap. onResume shows it.
        if (request == REQUEST_CAR && result == RESULT_OK && step() == FirstRun.CAR && carConfirmed()) index++;
    }

    private void next() {
        if (!FirstRun.canNext(step(), carConfirmed(), Prefs.telemetryAnswered(this))) return;
        if (step() == FirstRun.AUTOMATIC && automatic != Prefs.applyAtBoot(this)) {
            MainActivity.setAutomatic(this, automatic);
        }
        if (step() == FirstRun.DONE) {
            Prefs.setFirstRunDone(this);
            LogFile.append(this, "first start done");
            finish();
            return;
        }
        go(index + 1);
    }

    private void show() {
        setContentView(build());
    }

    private View build() {
        int side = dp(narrow ? 16 : 32);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(narrow ? 0 : dp(8), dp(narrow ? 12 : 24), 0, dp(12));
        column.addView(dots(), new LinearLayout.LayoutParams(-2, -2));
        int s = step();
        String title, body;
        if (s == FirstRun.WELCOME) {
            title = Tr.t("Stop-start off, every time you start the car");
            body = Tr.t("No Start-Stop turns your car's engine stop-start off for you each time the engine starts. "
                    + "You can also switch it by tap.");
        } else if (s == FirstRun.CAR) {
            title = Tr.t("Your car");
            body = Tr.t("Pick the CAN box your head unit uses. The app sends nothing to the car until you confirm it.");
        } else if (s == FirstRun.AUTOMATIC) {
            title = Tr.t("Switch off at engine start");
            body = Tr.t("The app turns stop-start off every time the engine starts.");
        } else if (s == FirstRun.DIAGNOSTICS) {
            title = MainActivity.consentTitle();
            body = MainActivity.consentText();
        } else {
            title = Tr.t("Ready to drive");
            body = FirstRun.doneText(Prefs.applyAtBoot(this));
        }
        TextView t = Ui.text(this, title, narrow ? 22 : 28, Ui.TEXT, Ui.medium());
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(16);
        column.addView(t, titleLp);
        TextView b = Ui.body(this, body, 16, Ui.REASON);
        b.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(-1, -2);
        bodyLp.topMargin = dp(8);
        column.addView(b, bodyLp);
        if (s == FirstRun.CAR) carStep(column);
        else if (s == FirstRun.AUTOMATIC) automaticStep(column);
        else if (s == FirstRun.DIAGNOSTICS) diagnosticsStep(column);

        ScrollView scroll = new ScrollView(this);
        Ui.MaxWidth limit = new Ui.MaxWidth(this, dp(640));
        limit.addView(column, new FrameLayout.LayoutParams(-1, -2));
        scroll.addView(limit, new FrameLayout.LayoutParams(-1, -2));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundDrawable(Ui.page());
        // Drops taps while another app's window covers this one, so an overlay cannot answer for the user.
        root.setFilterTouchesWhenObscured(true);
        if (narrow) {
            scroll.setPadding(side, 0, side, 0);
            root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        } else {
            LinearLayout content = new LinearLayout(this);
            StateRing ring = new StateRing(this);
            ring.show(AssumedState.OFF, 0);
            ring.setEnabled(false);
            ring.setFocusable(false);
            ring.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            content.addView(ring, new LinearLayout.LayoutParams(dp(360), -1));
            scroll.setPadding(0, 0, side, 0);
            content.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1f));
            root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        }
        root.addView(Ui.line(this), new LinearLayout.LayoutParams(-1, 1));
        root.addView(buttons(side), new LinearLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != narrow) {
                    narrow = !narrow;
                    v.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()) show();
                        }
                    });
                }
            }
        });
        return root;
    }

    /** One dot per step before Done: green up to this one. */
    private View dots() {
        LinearLayout row = new LinearLayout(this);
        int n = steps.length - 1;
        for (int i = 0; i < n; i++) {
            View d = new View(this);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            if (i <= index) g.setColor(i == index ? Ui.ACCENT : 0x9935D6A0);
            else g.setStroke(dp(2), Ui.MUTED);
            d.setBackgroundDrawable(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(10), dp(10));
            if (i > 0) lp.leftMargin = dp(10);
            row.addView(d, lp);
        }
        row.setContentDescription(index < n ? Tr.t("Step {0} of {1}", index + 1, n) : Tr.t("All steps done"));
        return row;
    }

    private void carStep(LinearLayout column) {
        boolean confirmed = carConfirmed();
        if (confirmed) {
            TextView v = Ui.text(this, Tr.t("Confirmed: {0}", CarSetup.choiceTitle(Prefs.setupChoice(this))), 18, Ui.ACCENT,
                    Ui.medium());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(20);
            column.addView(v, lp);
        }
        TextView open = button(confirmed ? Tr.t("Change CAN box") : Tr.t("Choose your CAN box"), !confirmed);
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCar();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(56 + Ui.shadowDp()));
        lp.topMargin = dp(16);
        column.addView(open, lp);
    }

    private void automaticStep(LinearLayout column) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(4), dp(4), dp(4), dp(4 + Ui.shadowDp()));
        card.setBackgroundDrawable(Ui.card(this));
        toggle(card, Tr.t("Switch off at engine start"), Tr.t("One switch each time the engine starts."), automatic,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        automatic = !automatic;
                        show();
                    }
                });
        card.addView(Ui.line(this), new LinearLayout.LayoutParams(-1, 1));
        boolean on = StartListener.enabled(this);
        toggle(card, Tr.t("Background start"), StartListener.available(this)
                        ? Tr.t("Optional. Starts the app when the head unit powers on.")
                        : Tr.t("Not allowed by this head unit."),
                on, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        askedBackground = true;
                        if (startDialog != null) startDialog.dismiss();
                        startDialog = BackgroundStart.ask(FirstRunActivity.this);
                    }
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        column.addView(card, lp);
        if (askedBackground && !on) {
            TextView caption = Ui.body(this, Tr.t("Not allowed yet. You can turn it on later in Settings."), 14, Ui.WARN);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-1, -2);
            cLp.topMargin = dp(8);
            column.addView(caption, cLp);
        }
    }

    private void diagnosticsStep(LinearLayout column) {
        LinearLayout row = new LinearLayout(this);
        boolean answered = Prefs.telemetryAnswered(this), on = Prefs.telemetry(this);
        TextView share = button(Tr.t("Share"), false);
        TextView dont = button(Tr.t("Don't share"), false);
        if (answered) (on ? share : dont).setBackgroundDrawable(Ui.outlined(this, Ui.ACCENT));
        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answer(true);
            }
        });
        dont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answer(false);
            }
        });
        row.addView(share, new LinearLayout.LayoutParams(0, dp(56 + Ui.shadowDp()), 1f));
        LinearLayout.LayoutParams dontLp = new LinearLayout.LayoutParams(0, dp(56 + Ui.shadowDp()), 1f);
        dontLp.leftMargin = dp(12);
        row.addView(dont, dontLp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        column.addView(row, lp);
    }

    private void answer(boolean share) {
        MainActivity.applyTelemetry(this, share);
        go(index + 1);
    }

    /** Back, Skip where it is safe, and Next (Done on the last step). */
    private View buttons(int side) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(side, dp(10), side, dp(10));
        int s = step();
        if (index > 0) {
            TextView back = button(Tr.t("Back"), false);
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    go(index - 1);
                }
            });
            bar.addView(back, new LinearLayout.LayoutParams(-2, dp(56 + Ui.shadowDp())));
        }
        bar.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        if (FirstRun.canSkip(s)) {
            TextView skip = Ui.text(this, Tr.t("Skip"), 18, Ui.TEXT, Ui.medium());
            skip.setGravity(Gravity.CENTER);
            skip.setPadding(dp(20), 0, dp(20), 0);
            skip.setBackgroundDrawable(Ui.ghost(this, false));
            skip.setContentDescription(s == FirstRun.AUTOMATIC ? Tr.t("Skip, leave the automatic switch as it is") : Tr.t("Skip"));
            skip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    go(index + 1);
                }
            });
            bar.addView(skip, new LinearLayout.LayoutParams(-2, dp(56)));
        }
        boolean can = FirstRun.canNext(s, carConfirmed(), Prefs.telemetryAnswered(this));
        // On the diagnostics step the two answers move on; Next only once it is answered, on the way back.
        if (s != FirstRun.DIAGNOSTICS || can) {
            TextView next = button(s == FirstRun.DONE ? Tr.t("Done") : Tr.t("Next"), can);
            next.setEnabled(can);
            if (!can) next.setTextColor(Ui.DISABLED_TEXT);
            next.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    next();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(56 + Ui.shadowDp()));
            lp.leftMargin = dp(12);
            bar.addView(next, lp);
        }
        return bar;
    }

    private TextView button(String label, boolean primary) {
        TextView b = Ui.text(this, label, 18, Ui.TEXT, Ui.medium());
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setMinWidth(dp(120));
        b.setPadding(dp(28), 0, dp(28), dp(Ui.shadowDp()));
        b.setBackgroundDrawable(primary ? Ui.primary(this) : Ui.neutral(this));
        return b;
    }

    /** A row with a title, a hint, On or Off and a drawn switch; the whole row is tappable. */
    private void toggle(LinearLayout card, String title, String hint, boolean on, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(16), dp(8));
        row.setMinimumHeight(dp(64));
        row.setBackgroundDrawable(Ui.ghost(this, false));
        row.setClickable(true);
        row.setOnClickListener(onClick);
        row.setContentDescription(title + ": " + (on ? Tr.t("on") : Tr.t("off")));
        LinearLayout label = new LinearLayout(this);
        label.setOrientation(LinearLayout.VERTICAL);
        label.addView(Ui.text(this, title, 18, Ui.TEXT, Ui.medium()));
        label.addView(Ui.body(this, hint, 14, Ui.MUTED));
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView word = Ui.text(this, on ? Tr.t("On") : Tr.t("Off"), 16, on ? Ui.TEXT : Ui.MUTED, Ui.medium());
        LinearLayout.LayoutParams wordLp = new LinearLayout.LayoutParams(-2, -2);
        wordLp.leftMargin = dp(12);
        row.addView(word, wordLp);
        Ui.Switch sw = new Ui.Switch(this);
        sw.setOn(on, false);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(52), dp(30));
        swLp.leftMargin = dp(10);
        row.addView(sw, swLp);
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
