package com.furgo.nostartstop;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Marks what the driver does while car data is recorded, opened from Settings. Keeps its own link to the CAN box:
 * the main screen closes its link, and with it the recording, while another screen is shown.
 */
public class MarkActivity extends Activity implements CanBox.Listener {
    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final long REQUERY_MS = 5000;
    private static final String SAVED_OPEN = "open", SAVED_STARTED = "started", SAVED_NOTE = "note";

    private final Handler handler = new Handler();
    private final Marks marks = new Marks();
    private CanBox box;
    private final TextView[] buttons = new TextView[Marks.ACTIONS.length];
    private TextView status;
    private EditText note;
    private boolean builtNarrow;
    private boolean linked;   // the CAN box link is open, so frames are recorded

    // Reopens a link that did not open and asks again, as the main screen does, so recording does not stop silently.
    private final Runnable requery = new Runnable() {
        @Override
        public void run() {
            if (!linked) {
                linked = box.open();
                render();
            }
            if (linked) box.query();
            handler.postDelayed(this, REQUERY_MS);
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            String expired = marks.expire(SystemClock.elapsedRealtime());
            if (expired != null) LogFile.append(MarkActivity.this, expired);
            render();
            if (marks.open() >= 0) handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        box = new CanBox(this, this);
        if (savedInstanceState != null) {
            marks.restore(savedInstanceState.getInt(SAVED_OPEN, -1), savedInstanceState.getLong(SAVED_STARTED),
                    savedInstanceState.getString(SAVED_NOTE));
        }
        setContentView(build());
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(SAVED_OPEN, marks.open());
        out.putLong(SAVED_STARTED, marks.startedAt());
        out.putString(SAVED_NOTE, marks.note());
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration c) {
        super.onConfigurationChanged(c);
        if ((c.screenWidthDp < Ui.NARROW_DP) != builtNarrow) rebuild();
    }

    private void rebuild() {
        String typed = note.getText().toString();
        setContentView(build());
        note.setText(typed);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recording was switched off: there is nothing to mark.
        if (!Prefs.captureFrames(this)) {
            finish();
            return;
        }
        box.setCaptureFrames(true);
        linked = false;
        requery.run();
        if (marks.open() >= 0) tick.run();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        handler.removeCallbacks(requery);
        // Close or Back with an action open: the log still gets its end.
        if (isFinishing()) {
            String line = marks.close(SystemClock.elapsedRealtime());
            if (line != null) LogFile.append(this, line);
        }
        box.close();
        linked = false;
        super.onPause();
    }

    @Override
    public void onEcho(boolean echo) {
    }

    @Override
    public void onLog(String line) {
        LogFile.append(this, line);
    }

    private View build() {
        int side = dp(24);
        builtNarrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundDrawable(Ui.page());
        root.setPadding(side, 0, side, dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(64));
        TextView title = Ui.text(this, Tr.t("MARK ACTIONS"), 20, TEXT, Ui.medium());
        title.setLetterSpacing(0.12f);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = button(Tr.t("Close"));
        close.setPadding(dp(24), 0, dp(24), dp(Ui.shadowDp()));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(-2, dp(48 + Ui.shadowDp())));
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        root.addView(Ui.body(this, Tr.t("Tap an action just before you do it, then tap Done just after. "
                + "Leave about 10 s between actions."), 15, Ui.REASON), new LinearLayout.LayoutParams(-1, -2));
        status = Ui.text(this, "", 16, TEXT, Ui.medium());
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(8);
        root.addView(status, statusLp);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        int columns = builtNarrow ? 2 : 3;
        LinearLayout row = null;
        for (int i = 0; i < Marks.ACTIONS.length; i++) {
            if (i % columns == 0) {
                row = new LinearLayout(this);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
                rowLp.topMargin = dp(12);
                grid.addView(row, rowLp);
            }
            final int action = i;
            TextView b = button("");
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onTap(action);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(64 + Ui.shadowDp()), 1f);
            if (i % columns > 0) lp.leftMargin = dp(12);
            row.addView(b, lp);
            buttons[i] = b;
        }
        // Keeps the last row's buttons as wide as the others.
        for (int i = Marks.ACTIONS.length % columns; i > 0 && i < columns; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
            lp.leftMargin = dp(12);
            row.addView(new View(this), lp);
        }

        note = new EditText(this);
        note.setHint(Tr.t("Something else: what it is (optional, goes in the log)"));
        note.setHintTextColor(MUTED);
        note.setTextColor(TEXT);
        note.setSingleLine(true);
        note.setInputType(InputType.TYPE_CLASS_TEXT);
        note.setBackgroundDrawable(Ui.shape(this, 0, 12, 1, Ui.CARD_EDGE));
        note.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1, -2);
        noteLp.topMargin = dp(12);
        grid.addView(note, noteLp);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.setFilterTouchesWhenObscured(true);
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != builtNarrow) {
                    builtNarrow = !builtNarrow;
                    v.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()) rebuild();
                        }
                    });
                }
            }
        });
        return root;
    }

    private TextView button(String label) {
        TextView b = Ui.text(this, label, 17, TEXT, Ui.medium());
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(8), 0, dp(8), dp(Ui.shadowDp()));
        b.setBackgroundDrawable(Ui.neutral(this));
        return b;
    }

    private void onTap(int action) {
        // Nothing is recorded without the link: only an open action may still be marked done.
        if (!linked && marks.open() < 0) return;
        String line = marks.tap(action, SystemClock.elapsedRealtime(), note.getText().toString());
        if (line == null) return;
        if (marks.open() == action) {
            box.markWindow();
            if (action == Marks.OTHER) note.setText("");
        }
        LogFile.append(this, line);
        handler.removeCallbacks(tick);
        tick.run();
    }

    private void render() {
        int open = marks.open();
        long seconds = open < 0 ? 0 : (SystemClock.elapsedRealtime() - marks.startedAt()) / 1000;
        status.setText(open >= 0 ? Tr.t("Now: {0}. Tap Done when it has happened.", Tr.t(Marks.LABELS[open]))
                : linked ? Tr.t("Ready. Recording car data.")
                : Tr.t("Not connected to the car: nothing is recorded. Trying again."));
        status.setTextColor(open < 0 && !linked ? Ui.WARN : TEXT);
        for (int i = 0; i < buttons.length; i++) {
            TextView b = buttons[i];
            boolean usable = open == i || (open < 0 && linked);
            b.setText(open == i ? Tr.t("Done · {0} s", seconds) : Tr.t(Marks.LABELS[i]));
            b.setEnabled(usable);
            b.setTextColor(usable ? TEXT : Ui.DISABLED_TEXT);
            b.setBackgroundDrawable(open == i ? Ui.primary(this) : usable ? Ui.neutral(this) : Ui.dashed(this));
        }
    }

    private int dp(float v) {
        return Ui.dp(this, v);
    }
}
