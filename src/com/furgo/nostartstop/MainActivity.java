package com.furgo.nostartstop;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.Layout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity implements CanBox.Listener {
    private static final int BG = 0xFF0B0E13;
    private static final int CARD = 0xFF151A22;
    private static final int CARD_EDGE = 0xFF232A35;
    private static final int TEXT = 0xFFEAEFF5;
    private static final int MUTED = 0xFF8792A2;
    private static final int ACCENT = 0xFF35D6A0;   // link up, command answered
    private static final int WARN = 0xFFFFB02E;     // no answer, nothing sent
    private static final int LINK_BAD = 0xFFFF6B5E;
    private static final int PRIMARY = 0xFF187A5A;  // 4.5:1 against TEXT
    private static final int PRIMARY_PRESSED = 0xFF1F8F6C;
    private static final int NEUTRAL = 0xFF1D2430;
    private static final int OFF_EDGE = 0xFF5B6678;   // border of the card, and of a button, for stop-start off
    private static final int NEUTRAL_PRESSED = 0xFF2B3544;
    private static final int DISABLED_TEXT = 0xFF8A93A6;
    private static final int REASON = 0xFFC9CFDB;

    private static final long REQUERY_MS = 5000;
    private static final long STALE_MS = 12000;
    private static final long NOTE_MS = 3000;

    private static final int LINK_WAITING = 0, LINK_LIVE = 1, LINK_DOWN = -1;

    private final Handler handler = new Handler();

    private CanBox box;
    private DeviceWatch watch;
    private boolean opened;
    private int link = LINK_WAITING;
    private long lastFrameAt;
    private static final long HOLD_MS = ManualSwitch.HOLD_MS;
    private final ManualSwitch manual = new ManualSwitch();
    private String result = "";    // outcome of the last switch command
    private int resultColor = MUTED;
    private String note;           // replaces the result line for a few seconds

    private float density;
    private TextView linkView;
    private Boolean startShown;      // the background start state last seen, to log a change made in Settings
    private Toggle bootSwitch;
    private boolean askingAboutDiagnostics;
    private boolean fromOwnScreen;
    private boolean setupPending;   // back from a screen of this app: the car setup is not opened again
    private TextView footerFail;     // a failed diagnostics send, shown only then
    private TextView feedback;
    private LinearLayout switchBox;
    private TextView switchButton;
    private TextView switchSub;      // "Turns it ON" or "Turns it OFF" under the button's label
    private TextView assumedWord;
    private TextView assumedHint;
    private TextView linkReason;     // before the hint: why the app cannot reach the car
    private TextView stateTag;       // ASSUMED, FROM THE CAR or SENT under the state word
    private TextView switchTime;     // beside the tag: the time of the last switch, "21:57 · automatic"
    private LinearLayout tagRow;
    /** The state a tap's switch implies while the model is unknown, or UNKNOWN; sentShownFor is that switch's time. */
    private int sentShown = AssumedState.UNKNOWN;
    private long sentShownFor;
    private float wordSp;
    private StateBadge badge;
    private LinearLayout stateCard;
    private TextView wrongButton;
    private LinearLayout setRow;      // shown instead of wrongButton while the state is unknown
    private TextView setOnButton, setOffButton;
    private long reportedAt = -HOLD_MS;
    /** Below this width (split screen) the screen is one scrolling column. */
    private static final int NARROW_DP = 900;
    private boolean narrow;
    private View rootView;

    private final Runnable requery = new Runnable() {
        @Override
        public void run() {
            if (link == LINK_LIVE && SystemClock.elapsedRealtime() - lastFrameAt > STALE_MS) {
                link = LINK_WAITING;
                render();
            }
            if (opened) box.query();
            handler.postDelayed(this, REQUERY_MS);
        }
    };

    private final Runnable phaseTimeout = new Runnable() {
        @Override
        public void run() {
            int outcome = manual.timeout();
            if (outcome == ManualSwitch.NO_FRAME) showResult("No answer from the car. Nothing sent.", WARN);
            else if (outcome == ManualSwitch.NO_ANSWER) showResult("No answer from the car.", WARN);
            else if (outcome == ManualSwitch.SENT) showSent();
        }
    };

    private final Runnable rerender = new Runnable() {
        @Override
        public void run() {
            render();
        }
    };

    private final Runnable assumedChanged = new Runnable() {
        @Override
        public void run() {
            render();
        }
    };

    private final Runnable relayout = new Runnable() {
        @Override
        public void run() {
            boolean n = rootView.getWidth() < dp(NARROW_DP);
            if (n == narrow) return;
            narrow = n;
            setContentView(buildUi());
            render();
            renderFooter();
        }
    };

    private final Runnable shareChanged = new Runnable() {
        @Override
        public void run() {
            renderFooter();
        }
    };

    /** After a confirmed tap: the time then shows beside the tag, like an automatic switch. */
    private final Runnable clearSent = new Runnable() {
        @Override
        public void run() {
            if (resultColor != ACCENT) return;
            result = "";
            render();
        }
    };

    private final Runnable clearNote = new Runnable() {
        @Override
        public void run() {
            note = null;
            render();
        }
    };

    /** The stop-start symbol: the "A" in a circular arrow, struck through when off; a dashed ring with "?" when unknown. */
    private final class StateBadge extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private int state = AssumedState.UNKNOWN;
        private final RectF arc = new RectF();
        private DashPathEffect dash;

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            float u = Math.min(w, h), r = u * 0.42f;
            arc.set(w / 2f - r, h / 2f - r, w / 2f + r, h / 2f + r);
            dash = new DashPathEffect(new float[]{u * 0.14f, u * 0.1f}, 0);
        }

        StateBadge(Context c) {
            super(c);
        }

        void setState(int s) {
            if (s == state) return;
            state = s;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), u = Math.min(w, h), cx = w / 2, cy = h / 2;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setPathEffect(null);
            if (state != AssumedState.UNKNOWN) {
                int color = state == AssumedState.OFF ? ACCENT : TEXT;
                float r = u * 0.42f, sw = u * 0.07f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(sw);
                paint.setColor(color);
                c.drawArc(arc, 300, 285, false, paint);
                double end = Math.toRadians(225);
                float px = cx + r * (float) Math.cos(end), py = cy + r * (float) Math.sin(end);
                float tx = -(float) Math.sin(end), ty = (float) Math.cos(end), nx = ty, ny = -tx;
                float len = u * 0.22f, half = u * 0.15f;
                path.reset();
                path.moveTo(px + tx * len, py + ty * len);
                path.lineTo(px + nx * half, py + ny * half);
                path.lineTo(px - nx * half, py - ny * half);
                path.close();
                paint.setStyle(Paint.Style.FILL_AND_STROKE);
                paint.setStrokeWidth(sw * 0.4f);
                c.drawPath(path, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextSize(u * 0.56f);
                c.drawText("A", cx, cy + u * 0.2f, paint);
                if (state == AssumedState.OFF) {
                    float d = u * 0.43f;
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(sw * 1.6f);
                    paint.setColor(CARD);
                    c.drawLine(cx - d, cy + d * 0.55f, cx + d, cy - d * 0.55f, paint);
                    paint.setStrokeWidth(sw * 0.9f);
                    paint.setColor(color);
                    c.drawLine(cx - d, cy + d * 0.55f, cx + d, cy - d * 0.55f, paint);
                }
            } else {
                float sw = u * 0.07f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(sw);
                paint.setColor(WARN);
                paint.setStrokeCap(Paint.Cap.BUTT);
                paint.setPathEffect(dash);
                c.drawCircle(cx, cy, u / 2 - sw, paint);
                paint.setPathEffect(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextSize(u * 0.5f);
                c.drawText("?", cx, cy + u * 0.18f, paint);
            }
        }
    }

    private static final class Toggle {
        FrameLayout track;
        View knob;
        TextView word;
        View row;        // read out as "<title>: on" or "off"
        String title;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        box = new CanBox(this, this);
        narrow = getResources().getConfiguration().screenWidthDp < NARROW_DP;
        setContentView(buildUi());
        LogFile.append(this, "app opened, version " + versionName() + ", android " + Build.VERSION.RELEASE
                + " (sdk " + Build.VERSION.SDK_INT + "), " + Build.MODEL + ", " + display() + ", "
                + DeviceWatch.facts(this) + ", " + CarProfile.describe(DeviceWatch.vendorCarVersion(this)));
        watch = new DeviceWatch(this, this);
        watch.start();
        render();
    }

    @Override
    protected void onDestroy() {
        watch.stop();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** For example "display 1920x720, 240 dpi": the head units' panels and densities differ. */
    private String display() {
        DisplayMetrics m = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(m);
        return "display " + m.widthPixels + "x" + m.heightPixels + ", " + m.densityDpi + " dpi";
    }

    private String versionName() {
        return versionName(this);
    }

    static String versionName(Context c) {
        try {
            String name = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return name == null || name.isEmpty() ? "unknown" : name;
        } catch (Exception e) {
            return "unknown";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        link = LINK_WAITING;
        result = "";
        BootService.onRunningChanged = rerender;
        Prefs.onAssumedChanged = assumedChanged;
        WatchService.start(this, PowerWatch.BY_APP);
        box.setCaptureFrames(Prefs.captureFrames(this));
        opened = box.open();
        if (!opened) link = LINK_DOWN;
        // A brief overlay (reverse camera, volume panel) must not cut the hold short.
        if (manual.resume(SystemClock.elapsedRealtime())) hold();
        else render();
        if (opened) box.query();
        handler.postDelayed(requery, REQUERY_MS);
        askAboutDiagnostics();
        // Once per return to the app: backing out of the setup must not open it again at once.
        boolean askSetup = !fromOwnScreen && CanBox.setupDecision(this) == CarSetup.ASK;
        fromOwnScreen = false;
        // Opened once this screen has the focus: a main screen recreated at launch resumes twice, and only the one
        // that is shown gets the focus.
        setupPending = askSetup;
        Telemetry.onChange = shareChanged;
        Telemetry.refresh(this);
        renderFooter();
        // Settings offers the install; here only a notification for a release that is no longer newer goes.
        if (UpdateCheck.offerable(Prefs.latestTag(this), versionName(), Prefs.betaProgram(this)) == null) UpdateJob.cancelNotification(this);
        UpdateJob.schedule(this, true);
    }

    @Override
    protected void onPause() {
        setupPending = false;
        handler.removeCallbacks(requery);
        handler.removeCallbacks(phaseTimeout);
        handler.removeCallbacks(clearSent);
        BootService.onRunningChanged = null;
        if (Prefs.onAssumedChanged == assumedChanged) Prefs.onAssumedChanged = null;
        if (Telemetry.onChange == shareChanged) Telemetry.onChange = null;
        manual.pause();
        box.close();
        opened = false;
        super.onPause();
    }

    @Override
    public void onEcho(boolean echo) {
        link = LINK_LIVE;
        lastFrameAt = SystemClock.elapsedRealtime();
        int action = manual.frame(echo);
        if (action == ManualSwitch.SEND) {
            handler.removeCallbacks(phaseTimeout);
            send();
        } else if (action == ManualSwitch.CONFIRMED) {
            handler.removeCallbacks(phaseTimeout);
            hold();
        } else {
            render();
        }
    }

    /** Called with a status frame that has just arrived, so the bit is picked from the car's current echo. */
    private void send() {
        if (BootService.running) {
            render();
            return;
        }
        boolean unknownBefore = Prefs.assumedState(this) == AssumedState.UNKNOWN;
        int bit = box.toggle();
        if (bit < 0) {
            showResult("Could not send to the car. Nothing sent.", WARN);
            return;
        }
        Prefs.recordSwitch(this, false);
        if (unknownBefore) {
            // The model does not count this switch; the car turned stop-start on at its start, so it is off now.
            sentShown = sentShown == AssumedState.OFF ? AssumedState.ON : AssumedState.OFF;
            sentShownFor = Prefs.lastSwitchAt(this);
        }
        if (manual.sent(bit, SystemClock.elapsedRealtime()) == ManualSwitch.HOLD) {
            hold();
            return;
        }
        handler.postDelayed(phaseTimeout, ManualSwitch.ANSWER_MS);
        render();
    }

    /** Runs the timer of a hold the phase machine has just entered. */
    private void hold() {
        handler.postDelayed(phaseTimeout, manual.holdLeft(SystemClock.elapsedRealtime()));
        render();
    }

    private void showSent() {
        showResult(Feedback.sent(System.currentTimeMillis()), ACCENT);
        handler.removeCallbacks(clearSent);
        handler.postDelayed(clearSent, NOTE_MS);
    }

    @Override
    public void onLog(String line) {
        LogFile.append(this, line);
        // The beta link learns the car only after it opens; the card must follow at once.
        if (line.startsWith("beta: ")) render();
    }

    private void showResult(String text, int color) {
        result = text;
        resultColor = color;
        render();
    }

    private void flash(String message) {
        note = message;
        handler.removeCallbacks(clearNote);
        handler.postDelayed(clearNote, NOTE_MS);
        render();
    }

    private void onSwitchTap() {
        int action = manual.tap(BootService.running, shownLink() == LINK_DOWN);
        if (action == ManualSwitch.NOTHING) return;
        if (action == ManualSwitch.NO_LINK) {
            flash(CanBox.setupDecision(this) == CarSetup.ASK ? "Confirm your car first. Nothing sent."
                    : "Not connected to the car. Nothing sent.");
            return;
        }
        note = null;
        handler.removeCallbacks(clearNote);
        result = "";
        box.query();
        handler.postDelayed(phaseTimeout, ManualSwitch.ANSWER_MS);
        render();
    }

    private void toggleBoot() {
        boolean on = !Prefs.applyAtBoot(this);
        Prefs.setApplyAtBoot(this, on);
        onLog(on ? "automatic switch on" : "automatic switch off");
        if (on) {
            WatchService.start(this, PowerWatch.BY_APP);
        } else {
            stopService(new Intent(this, WatchService.class));
            Prefs.assumedEnd(this, "automatic switch off");
        }
        render();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || !setupPending) return;
        setupPending = false;
        if (CanBox.setupDecision(this) == CarSetup.ASK) openOwn(SetupActivity.class);
    }

    private void openOwn(Class<? extends Activity> screen) {
        fromOwnScreen = true;
        startActivity(new Intent(this, screen));
    }

    /** Asked once, on the first launch of a build that can share diagnostics. Nothing is sent before an answer. */
    private void askAboutDiagnostics() {
        if (!Telemetry.configured() || Prefs.telemetryAnswered(this) || askingAboutDiagnostics) return;
        askingAboutDiagnostics = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Share the app's log with the developer?")
                .setMessage("Send this app's log to the developer? Each line includes the app version, "
                        + "Android version, head unit model and a random ID. The log holds the commands "
                        + "sent to the car and the car's replies. With Record car data on, it also holds raw "
                        + "car data that may include vehicle details.\n\n"
                        + "You can change this later with Share diagnostics in Settings.")
                .setCancelable(false)
                .setPositiveButton("Share", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        askingAboutDiagnostics = false;
                        setTelemetry(true);
                    }
                })
                .setNegativeButton("Don't share", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        askingAboutDiagnostics = false;
                        setTelemetry(false);
                    }
                })
                .show();
        // An overlay from another app must not be able to answer it.
        dialog.getWindow().getDecorView().setFilterTouchesWhenObscured(true);
    }

    private void setTelemetry(boolean on) {
        Prefs.setTelemetry(this, on);
        if (on) {
            onLog("diagnostics sharing on");
        } else {
            onLog("diagnostics sharing off");
            Telemetry.clear(this);
        }
        UpdateJob.schedule(this, false);
        renderBoot();
        Telemetry.refresh(this);
        renderFooter();
    }

    /** Only a failed diagnostics send shows on this screen; the Log screen in Settings shows the rest. */
    private void renderFooter() {
        ShareStatus st = Telemetry.configured() ? ShareLine.now(this) : null;
        boolean failed = st != null && st.dot == ShareStatus.FAILED;
        footerFail.setText(failed ? st.text : "");
        footerFail.setVisibility(failed ? View.VISIBLE : View.GONE);
    }

    /** The link as shown: down while the car is not supported, without forgetting the state behind it. */
    private int shownLink() {
        return box.unsupported() != null ? LINK_DOWN : link;
    }

    private void render() {
        boolean setup = CanBox.setupDecision(this) == CarSetup.ASK;
        boolean unsupported = !setup && box.unsupported() != null;
        int shown = setup ? LINK_DOWN : shownLink();
        renderLink(setup, unsupported, shown);

        boolean bootBusy = BootService.running;
        long last = Prefs.lastSwitchAt(this);
        boolean lastAtBoot = Prefs.lastSwitchAtBoot(this);
        Feedback f = Feedback.of(note, bootBusy, result, manual.pending(), shown == LINK_DOWN, setup, unsupported,
                Prefs.bootSwitchFailed(this), last, lastAtBoot);
        if (f.color != Feedback.KEEP) {
            feedback.setTextColor(f.color == Feedback.WARN ? WARN : f.color == Feedback.MUTED ? MUTED : resultColor);
        }

        boolean pending = manual.pending();
        boolean usable = !pending && !bootBusy && shown != LINK_DOWN;

        // A beta car profile reads the setting back: show that, not the model.
        Boolean reported = box.reportedOn();
        int model = Prefs.assumedState(this);
        if (model != AssumedState.UNKNOWN || reported != null || Prefs.ignitionOff(this)
                || Prefs.lastSwitchAt(this) != sentShownFor) {
            sentShown = AssumedState.UNKNOWN;
        }
        boolean sent = sentShown != AssumedState.UNKNOWN;
        int assumed = reported != null ? (reported ? AssumedState.ON : AssumedState.OFF) : sent ? sentShown : model;

        switchButton.setText(pending ? "Sending…" : "Switch stop-start");
        int buttonColor = usable ? TEXT : DISABLED_TEXT;
        switchButton.setTextColor(buttonColor);
        switchBox.setBackgroundDrawable(usable ? pressable(PRIMARY, PRIMARY_PRESSED, 0)
                : pressable(NEUTRAL, NEUTRAL_PRESSED, 2));
        boolean subShown = assumed != AssumedState.UNKNOWN && !pending && !bootBusy;
        switchSub.setVisibility(subShown ? View.VISIBLE : View.GONE);
        switchSub.setText(assumed == AssumedState.ON ? "Turns it OFF" : "Turns it ON");
        switchSub.setTextColor(buttonColor);

        int stateColor = assumed == AssumedState.OFF ? ACCENT : assumed == AssumedState.ON ? TEXT : WARN;
        badge.setState(assumed);
        stateCard.setBackgroundDrawable(shape(CARD, 20, 2, stateColor));
        badge.setContentDescription("Stop-start " + AssumedState.name(assumed).toLowerCase(Locale.ROOT)
                + (assumed == AssumedState.UNKNOWN ? ""
                : reported != null ? ", from the car" : sent ? ", from the switch sent" : ", assumed"));
        assumedWord.setText(AssumedState.name(assumed).toUpperCase(Locale.ROOT));
        fitWord();
        assumedWord.setTextColor(stateColor);
        if (assumed == AssumedState.UNKNOWN) {
            stateTag.setVisibility(View.GONE);
        } else {
            int tagColor = reported != null ? ACCENT : sent ? MUTED : WARN;
            stateTag.setText(reported != null ? "FROM THE CAR" : sent ? "SENT" : "ASSUMED");
            stateTag.setTextColor(tagColor);
            stateTag.setBackgroundDrawable(shape(0, 14, 2, tagColor));
            stateTag.setVisibility(View.VISIBLE);
        }
        // The idle line, the last switch of this cycle, moves next to the tag; any other line stays where it is.
        String time = f.idle && assumed != AssumedState.UNKNOWN
                ? Feedback.clock(last) + " · " + (lastAtBoot ? "automatic" : "tap") : null;
        String line = time != null || f.linkReason ? "" : f.text;
        linkReason.setText(f.linkReason ? f.text : "");
        linkReason.setVisibility(f.linkReason ? View.VISIBLE : View.GONE);
        feedback.setText(line);
        feedback.setVisibility(line.isEmpty() ? View.GONE : View.VISIBLE);
        switchTime.setText(time != null ? time : "");
        switchTime.setVisibility(time != null ? View.VISIBLE : View.GONE);
        tagRow.setVisibility(assumed == AssumedState.UNKNOWN ? View.GONE : View.VISIBLE);
        assumedHint.setText(Feedback.hint(assumed, reported != null, sent, usable, Prefs.applyAtBoot(this),
                Prefs.canSetAssumed(this)));
        boolean unknown = reported == null && model == AssumedState.UNKNOWN;
        boolean free = !pending && !bootBusy && SystemClock.elapsedRealtime() >= reportedAt + HOLD_MS;
        wrongButton.setVisibility(unknown || reported != null ? View.GONE : View.VISIBLE);
        setRow.setVisibility(unknown && reported == null ? View.VISIBLE : View.GONE);
        renderOutlined(wrongButton, !unknown && free, TEXT, 0xFF4A5568);
        boolean canSet = unknown && free && Prefs.canSetAssumed(this);
        // The colours of the state each one sets: white for on, green for off.
        renderOutlined(setOnButton, canSet, TEXT, OFF_EDGE);
        renderOutlined(setOffButton, canSet, ACCENT, ACCENT);
        renderBoot();
    }

    /** The link pill: quiet while connected or connecting, filled when something needs a look. */
    private void renderLink(boolean setup, boolean unsupported, int shown) {
        String label;
        int color;
        Drawable bg = null;
        if (setup) {
            label = "○  SET UP YOUR CAR ›";
            color = BG;
            StateListDrawable s = new StateListDrawable();
            s.addState(new int[]{android.R.attr.state_pressed}, shape(0xFFFFC560, 24, 0, 0));
            s.addState(new int[]{}, shape(WARN, 24, 0, 0));
            bg = s;
        } else if (unsupported) {
            label = "○  CAR NOT SUPPORTED";
            color = WARN;
            bg = shape(0x2EFFB02E, 24, 1, WARN);
        } else if (shown == LINK_LIVE) {
            label = "●  CONNECTED TO CAR";
            color = ACCENT;
        } else if (shown == LINK_DOWN) {
            label = "○  NOT CONNECTED";
            color = LINK_BAD;
            bg = shape(0x2EFF6B5E, 24, 1, LINK_BAD);
        } else {
            label = "○  CONNECTING…";
            color = MUTED;
        }
        linkView.setText(label);
        linkView.setContentDescription("Link: " + label.substring(label.indexOf(' ')).trim().replace(" ›", "")
                .toLowerCase(Locale.ROOT));
        linkView.setTextColor(color);
        linkView.setClickable(setup);
        linkView.setBackgroundDrawable(bg);
    }

    private void renderOutlined(TextView button, boolean enabled, int color, int edge) {
        button.setEnabled(enabled);
        button.setTextColor(enabled ? color : DISABLED_TEXT);
        button.setBackgroundDrawable(enabled ? outlined(edge) : dashed());
    }

    /** Sets the unknown state to what the user reads on the instrument cluster. Sends nothing to the car. */
    private void onSetTap(int state) {
        long now = SystemClock.elapsedRealtime();
        if (now < reportedAt + HOLD_MS || manual.pending() || BootService.running) return;
        if (!Prefs.setAssumedByHand(this, state)) return;
        // The row turns into "Car shows the other state": a second tap in the same place must not flip it.
        reportedAt = now;
        handler.postDelayed(rerender, HOLD_MS);
        flash("Set by hand. Nothing sent to the car.");
    }

    /** Logs what led to the shown state and flips it. Sends nothing to the car. */
    private void onWrongTap() {
        long now = SystemClock.elapsedRealtime();
        // A double tap would flip it straight back.
        if (now < reportedAt + HOLD_MS || manual.pending() || BootService.running) return;
        int result = Prefs.reportAssumedWrong(this, WatchService.seenCentivolts, WatchService.seenCentivoltsAt,
                WatchService.seenPowerState, WatchService.seenPowerStateAt);
        if (result == Prefs.REPORT_REFUSED) return;
        reportedAt = now;
        handler.postDelayed(rerender, HOLD_MS);
        flash(result == Prefs.REPORT_LOGGED ? "Noted in the log. Nothing sent to the car."
                : "Changed, but not logged: too many reports today. Nothing sent to the car.");
    }

    /** Shrinks the state word to one line when the column is narrow or the font scale is large. */
    private void fitWord() {
        int avail = assumedWord.getWidth() - assumedWord.getPaddingLeft() - assumedWord.getPaddingRight();
        if (avail <= 0) return;
        float size = wordSp * getResources().getDisplayMetrics().scaledDensity;
        TextPaint tp = new TextPaint(assumedWord.getPaint());
        tp.setTextSize(size);
        CharSequence t = assumedWord.getText();
        while (size > 12 * density && Layout.getDesiredWidth(t, tp) > avail) {
            size -= density;
            tp.setTextSize(size);
        }
        if (assumedWord.getTextSize() != size) assumedWord.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
    }

    private void renderBoot() {
        boolean startOn = StartListener.enabled(this);
        if (startShown == null || startOn != startShown) {
            if (startShown != null) onLog(startOn ? "background start on" : "background start off");
            startShown = startOn;
        }
        renderSwitch(bootSwitch, Prefs.applyAtBoot(this));
    }

    private void renderSwitch(Toggle t, boolean on) {
        t.word.setText(on ? "On" : "Off");
        t.word.setTextColor(on ? TEXT : MUTED);
        t.row.setContentDescription(t.title + ": " + (on ? "on" : "off"));
        t.track.setBackgroundDrawable(shape(on ? PRIMARY_PRESSED : NEUTRAL_PRESSED, 16, 0, 0));
        t.knob.setBackgroundDrawable(shape(on ? TEXT : MUTED, 12, 0, 0));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(24), dp(24));
        lp.gravity = Gravity.CENTER_VERTICAL | (on ? Gravity.RIGHT : Gravity.LEFT);
        lp.leftMargin = dp(4);
        lp.rightMargin = dp(4);
        t.knob.setLayoutParams(lp);
    }

    private View buildUi() {
        wordSp = narrow ? 52 : 104;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(narrow ? 16 : 32), 0, dp(narrow ? 16 : 32), dp(4));
        addHeader(page);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        switchBox = new LinearLayout(this);
        switchBox.setOrientation(LinearLayout.VERTICAL);
        switchBox.setGravity(Gravity.CENTER);
        switchBox.setClickable(true);
        // An overlay from another app must not be able to pass a tap through to the car.
        switchBox.setFilterTouchesWhenObscured(true);
        switchBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onSwitchTap();
            }
        });
        switchButton = text("", narrow ? 22 : 26, TEXT, true);
        switchButton.setGravity(Gravity.CENTER);
        switchBox.addView(switchButton, new LinearLayout.LayoutParams(-2, -2));
        switchSub = text("", 16, TEXT, false);
        switchSub.setAlpha(0.7f);
        switchSub.setGravity(Gravity.CENTER);
        switchBox.addView(switchSub, new LinearLayout.LayoutParams(-2, -2));
        actions.addView(switchBox, new LinearLayout.LayoutParams(-1, dp(narrow ? 72 : 168)));
        View slot = secondarySlot();

        if (narrow) {
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            cardLp.topMargin = dp(8);
            page.addView(stateCard(), cardLp);
            LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-1, -2);
            actionsLp.topMargin = dp(8);
            page.addView(actions, actionsLp);
            LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(-1, dp(48));
            slotLp.topMargin = dp(8);
            page.addView(slot, slotLp);
        } else {
            LinearLayout body = new LinearLayout(this);
            View card = stateCard();
            // At least as tall as the actions beside it; it grows for a long hint or feedback line.
            card.setMinimumHeight(dp(248));
            body.addView(card, new LinearLayout.LayoutParams(0, -2, 5f));
            LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(-1, dp(56));
            slotLp.topMargin = dp(12);
            actions.addView(slot, slotLp);
            LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(0, -2, 7f);
            actionsLp.leftMargin = dp(16);
            body.addView(actions, actionsLp);
            page.addView(body, new LinearLayout.LayoutParams(-1, -2));
        }

        LinearLayout.LayoutParams bootLp = new LinearLayout.LayoutParams(-1, -2);
        bootLp.topMargin = dp(8);
        bootSwitch = addSetting(page, bootLp, "Switch off at engine start", "One switch each time the engine starts.",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleBoot();
                    }
                });
        addFooter(page);

        // Only a guard: the wide layout fits the screen, the narrow one scrolls below the fold.
        ScrollView root = new ScrollView(this);
        root.setBackgroundColor(BG);
        root.setFillViewport(true);
        root.addView(page, new FrameLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(NARROW_DP)) != narrow) {
                    handler.removeCallbacks(relayout);
                    handler.post(relayout);
                }
            }
        });
        rootView = root;
        // Drops taps while another app's window covers this one.
        root.setFilterTouchesWhenObscured(true);
        return root;
    }

    /** Wide: the title, then Help, Settings and the link pill on one row. Narrow: the pill gets a row of its own. */
    private void addHeader(LinearLayout page) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(narrow ? 48 : 64));
        TextView title = text("NO START-STOP", narrow ? 18 : 22, TEXT, true);
        title.setLetterSpacing(0.12f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView helpView = headerLink("Help", HeaderIcon.HELP);
        helpView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(HelpActivity.class);
            }
        });
        TextView settingsView = headerLink("Settings", HeaderIcon.SETTINGS);
        settingsView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(SettingsActivity.class);
            }
        });
        // Shorter than the 64 dp header, so the buttons keep a gap to the status bar and the card below.
        int h = dp(44);
        header.addView(helpView, new LinearLayout.LayoutParams(-2, h));
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(-2, h);
        settingsLp.leftMargin = dp(8);
        header.addView(settingsView, settingsLp);
        linkView = text("", 16, MUTED, true);
        linkView.setSingleLine(true);
        linkView.setGravity(Gravity.CENTER);
        linkView.setPadding(dp(16), 0, dp(16), 0);
        linkView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CanBox.setupDecision(MainActivity.this) == CarSetup.ASK) openOwn(SetupActivity.class);
            }
        });
        if (narrow) {
            page.addView(header, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams linkLp = new LinearLayout.LayoutParams(-1, dp(40));
            linkLp.topMargin = dp(4);
            page.addView(linkView, linkLp);
        } else {
            // A fixed width, so Help and Settings stay put when the pill's label changes.
            FrameLayout pillSlot = new FrameLayout(this);
            pillSlot.addView(linkView, new FrameLayout.LayoutParams(-2, dp(48), Gravity.RIGHT | Gravity.CENTER_VERTICAL));
            LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(dp(260), dp(48));
            slotLp.leftMargin = dp(12);
            header.addView(pillSlot, slotLp);
            page.addView(header, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private TextView headerLink(String label, int icon) {
        TextView v = text(label, 15, TEXT, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(14), 0, dp(16), 0);
        v.setMinHeight(dp(44));
        v.setCompoundDrawables(new HeaderIcon(icon, TEXT, dp(18)), null, null, null);
        v.setCompoundDrawablePadding(dp(8));
        v.setContentDescription("Open " + label);
        // Outlined like Close on the other screens.
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(NEUTRAL_PRESSED, 16, 2, OFF_EDGE));
        s.addState(new int[]{}, shape(NEUTRAL, 16, 2, OFF_EDGE));
        v.setBackgroundDrawable(s);
        return v;
    }

    /** The version and the credit; a failed diagnostics send on the right, which opens Settings. */
    private void addFooter(LinearLayout page) {
        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setMinimumHeight(dp(narrow ? 40 : 28));
        TextView by = text(Version.label(versionName()) + " · by Lleïr Borràs", 13, MUTED, false);
        by.setSingleLine(true);
        by.setEllipsize(TextUtils.TruncateAt.END);
        footer.addView(by, new LinearLayout.LayoutParams(0, -2, 1f));
        footerFail = text("", 13, WARN, false);
        footerFail.setSingleLine(true);
        footerFail.setGravity(Gravity.CENTER_VERTICAL);
        footerFail.setPadding(dp(12), 0, 0, 0);
        footerFail.setVisibility(View.GONE);
        footerFail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(SettingsActivity.class);
            }
        });
        footer.addView(footerFail, new LinearLayout.LayoutParams(-2, -1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(4);
        page.addView(footer, lp);
    }

    /** A full-width setting row with a drawn switch on the right; the whole row is tappable. */
    private Toggle addSetting(LinearLayout page, LinearLayout.LayoutParams lp, String title, String hint,
            View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(20), dp(8), dp(20), dp(8));
        card.setBackgroundDrawable(pressable(CARD, NEUTRAL, 1));
        card.setClickable(true);
        card.setMinimumHeight(dp(narrow ? 64 : 72));
        card.setOnClickListener(onClick);
        LinearLayout label = new LinearLayout(this);
        label.setOrientation(LinearLayout.VERTICAL);
        label.addView(text(title, narrow ? 18 : 20, TEXT, true));
        label.addView(text(hint, 14, MUTED, false));
        card.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        Toggle t = new Toggle();
        t.row = card;
        t.title = title;
        t.word = text("Off", 16, MUTED, true);
        t.word.setGravity(Gravity.RIGHT);
        t.word.setMinWidth(dp(32));
        LinearLayout.LayoutParams wordLp = new LinearLayout.LayoutParams(-2, -2);
        wordLp.leftMargin = dp(12);
        card.addView(t.word, wordLp);
        t.track = new FrameLayout(this);
        t.knob = new View(this);
        t.track.addView(t.knob);
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(dp(56), dp(32));
        trackLp.leftMargin = dp(8);
        card.addView(t.track, trackLp);
        page.addView(card, lp);
        return t;
    }

    /** The label, the symbol and the state word, the tag row, the hint and the feedback line. */
    private View stateCard() {
        LinearLayout card = new LinearLayout(this);
        stateCard = card;
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(narrow ? 16 : 20), dp(12), dp(narrow ? 16 : 20), dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        badge = new StateBadge(this);
        int icon = dp(narrow ? 48 : 96);
        head.addView(badge, new LinearLayout.LayoutParams(icon, icon));
        LinearLayout stack = new LinearLayout(this);
        stack.setOrientation(LinearLayout.VERTICAL);
        TextView t = text("STOP-START", narrow ? 12 : 14, MUTED, true);
        t.setLetterSpacing(0.14f);
        stack.addView(t);
        assumedWord = text("", wordSp, TEXT, true);
        assumedWord.setIncludeFontPadding(false);
        assumedWord.setSingleLine(true);
        assumedWord.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                fitWord();
            }
        });
        stack.addView(assumedWord);
        LinearLayout.LayoutParams stackLp = new LinearLayout.LayoutParams(0, -2, 1f);
        stackLp.leftMargin = dp(narrow ? 12 : 16);
        head.addView(stack, stackLp);
        card.addView(head, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout tags = new LinearLayout(this);
        tagRow = tags;
        tags.setGravity(Gravity.CENTER_VERTICAL);
        stateTag = text("", 16, MUTED, true);
        stateTag.setLetterSpacing(0.08f);
        stateTag.setSingleLine(true);
        stateTag.setPadding(dp(12), dp(2), dp(12), dp(2));
        stateTag.setVisibility(View.GONE);
        tags.addView(stateTag, new LinearLayout.LayoutParams(-2, -2));
        switchTime = text("", 14, MUTED, false);
        switchTime.setSingleLine(true);
        switchTime.setVisibility(View.GONE);
        LinearLayout.LayoutParams tagsLp = new LinearLayout.LayoutParams(-1, -2);
        tagsLp.topMargin = dp(6);
        card.addView(tags, tagsLp);
        if (narrow) {
            // Its own line before the hint, so the hint's ellipsis can never cut the time.
            LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(-1, -2);
            timeLp.topMargin = dp(4);
            card.addView(switchTime, timeLp);
        } else {
            LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(0, -2, 1f);
            timeLp.leftMargin = dp(12);
            tags.addView(switchTime, timeLp);
        }

        linkReason = text("", narrow ? 16 : 20, REASON, false);
        linkReason.setVisibility(View.GONE);
        LinearLayout.LayoutParams reasonLp = new LinearLayout.LayoutParams(-1, -2);
        reasonLp.topMargin = dp(6);
        card.addView(linkReason, reasonLp);

        assumedHint = text("", narrow ? 16 : 20, TEXT, false);
        assumedHint.setMaxLines(2);
        assumedHint.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(6);
        card.addView(assumedHint, hintLp);

        feedback = text("", 16, MUTED, true);
        feedback.setVisibility(View.GONE);
        LinearLayout.LayoutParams feedbackLp = new LinearLayout.LayoutParams(-1, -2);
        feedbackLp.topMargin = dp(2);
        card.addView(feedback, feedbackLp);
        return card;
    }

    /** "Car shows the other state", or Started and Stopped while the state is unknown, in the same place. */
    private View secondarySlot() {
        FrameLayout slot = new FrameLayout(this);
        wrongButton = text("Car shows the other state", 16, MUTED, true);
        wrongButton.setGravity(Gravity.CENTER);
        wrongButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onWrongTap();
            }
        });
        slot.addView(wrongButton, new FrameLayout.LayoutParams(-1, -1));

        setRow = new LinearLayout(this);
        setOnButton = setButton("Started", AssumedState.ON);
        setOffButton = setButton("Stopped", AssumedState.OFF);
        setRow.addView(setOnButton, new LinearLayout.LayoutParams(0, -1, 1f));
        LinearLayout.LayoutParams offLp = new LinearLayout.LayoutParams(0, -1, 1f);
        offLp.leftMargin = dp(8);
        setRow.addView(setOffButton, offLp);
        slot.addView(setRow, new FrameLayout.LayoutParams(-1, -1));
        return slot;
    }

    private TextView setButton(String label, final int state) {
        TextView b = text(label, 16, MUTED, true);
        b.setGravity(Gravity.CENTER);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onSetTap(state);
            }
        });
        return b;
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

    private StateListDrawable pressable(int normal, int pressed, int strokeDp) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(pressed, 16, strokeDp, CARD_EDGE));
        s.addState(new int[]{}, shape(normal, 16, strokeDp, CARD_EDGE));
        return s;
    }

    private StateListDrawable outlined(int edge) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(NEUTRAL_PRESSED, 16, 2, edge));
        s.addState(new int[]{}, shape(NEUTRAL, 16, 2, edge));
        return s;
    }

    private StateListDrawable dashed() {
        GradientDrawable d = shape(0, 16, 0, 0);
        d.setStroke(dp(2), 0xFF39414F, dp(6), dp(5));
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{}, d);
        return s;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
