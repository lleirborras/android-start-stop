package com.furgo.nostartstop;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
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
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity implements CanBox.Listener {
    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final int ACCENT = Ui.ACCENT;
    private static final int WARN = Ui.WARN;
    private static final int LINK_BAD = Ui.LINK_BAD;
    private static final int DISABLED_TEXT = Ui.DISABLED_TEXT;
    private static final int REASON = Ui.REASON;

    private static final long REQUERY_MS = 5000;
    private static final long STALE_MS = 12000;
    private static final long NOTE_MS = 3000;
    private static final long FAIL_FLASH_MS = 1500;
    private static final long AUTO_NOTE_MS = 4000;

    private static final int LINK_WAITING = 0, LINK_LIVE = 1, LINK_DOWN = -1;

    /** The diagnostics question, word for word in the first start and in the fallback dialog. */
    static String consentTitle() {
        return Tr.t("Share the app's log with the developer?");
    }

    static String consentText() {
        return Tr.t("Send this app's log to the developer? Each line includes the app version, "
                + "Android version, head unit model and a random ID. The log holds the commands "
                + "sent to the car and the car's replies. With Record car data on, it also holds raw "
                + "car data that may include vehicle details.\n\n"
                + "You can change this later with Share diagnostics in Settings.");
    }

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
    private int sendFailure = Problem.SENT_OR_NONE;   // the last tap's switch, when nothing went out
    private boolean failFlash;     // the symbol shows the failure colour for FAIL_FLASH_MS
    private String autoNote;       // "Switched off at engine start", for AUTO_NOTE_MS
    private boolean twUtilBlocked; // the last open failed because Android hides the vendor class
    private String language;       // the language this screen was built in

    private float density;
    private LinearLayout linkBox;
    private View linkDot;
    private TextView linkView;
    private Boolean startShown;      // the background start state last seen, to log a change made in Settings
    private Toggle bootSwitch;
    private boolean askingAboutDiagnostics;
    private boolean fromOwnScreen;
    private boolean setupPending;   // back from a screen of this app: the car setup is not opened again
    private TextView footerFail;     // a failed diagnostics send, shown only then
    private View footerRow;
    private TextView statusLine;     // the feedback, or else the hint, on one line
    private FrameLayout switchBox;
    private TextView switchButton;
    private TextView switchSub;      // "Turns it ON" or "Turns it OFF" under the button's label
    private StateRing ring;
    private TextView assumedWord;
    private TextView stateTag;       // ASSUMED, FROM THE CAR or SENT under the state word
    private TextView switchTime;     // beside the tag, or under it when narrow: "21:57 · automatic"
    /** The state a tap's switch implies while the model is unknown, or UNKNOWN; sentShownFor is that switch's time. */
    private int sentShown = AssumedState.UNKNOWN;
    private long sentShownFor;
    private float wordSp;
    private TextView wrongButton;
    private LinearLayout setRow;      // shown instead of wrongButton while the state is unknown
    private TextView setOnButton, setOffButton;
    private long reportedAt = -HOLD_MS;
    private boolean narrow;
    private View rootView;
    private View ringFrame;
    private View slotView;
    private LinearLayout panel;
    private ImageView panelIcon;
    private LinearLayout panelText;
    private TextView panelTitle, panelBody, panelCaption, panelFix, panelHelp;
    private Problem problem;          // the panel shown, or null
    private PendingBar pendingBar;
    private ObjectAnimator shake;
    /** The next render shows the state as it is: after a (re)build or a return to the screen, nothing animates. */
    private boolean snap = true;
    /** Between onResume and onPause; a render outside it (a note running out, a relayout) starts no animation. */
    private boolean resumed;
    private int shownState = -1, shownTint;
    private String shownWord = "", shownTag, shownTime;
    private long shownLast;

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
            if (outcome == ManualSwitch.NO_FRAME) showFailure(Tr.t("No answer from the car. Nothing sent."), Problem.NO_FRAME);
            else if (outcome == ManualSwitch.NO_ANSWER) showResult(Tr.t("No answer from the car."), WARN);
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
            boolean n = rootView.getWidth() < dp(Ui.NARROW_DP);
            if (n == narrow) return;
            narrow = n;
            stopAnimations();
            snap = true;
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

    /** After a confirmed tap: the time then shows under the tag, like an automatic switch. */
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

    private final Runnable endFailFlash = new Runnable() {
        @Override
        public void run() {
            failFlash = false;
            render();
        }
    };

    private final Runnable clearAutoNote = new Runnable() {
        @Override
        public void run() {
            autoNote = null;
            render();
        }
    };

    /** A 3 dp amber segment running along the bottom of the button while a tap waits for the car. */
    private static final class PendingBar extends View {
        private final Paint paint = new Paint();
        private ValueAnimator loop;
        private float phase = -1;   // -1: a static full bar

        PendingBar(Context c) {
            super(c);
            paint.setColor(WARN);
            setVisibility(GONE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void run(boolean on) {
            if (on == (getVisibility() == VISIBLE)) return;
            if (loop != null) loop.cancel();
            loop = null;
            setVisibility(on ? VISIBLE : GONE);
            phase = -1;
            if (!on || !Motion.on(getContext())) {
                invalidate();
                return;
            }
            loop = ValueAnimator.ofFloat(0, 1);
            loop.setDuration(900);
            loop.setInterpolator(new LinearInterpolator());
            loop.setRepeatCount(ValueAnimator.INFINITE);
            loop.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    phase = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            loop.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            if (phase < 0) {
                c.drawRect(0, 0, w, getHeight(), paint);
                return;
            }
            float left = (phase * 1.3f - 0.3f) * w;
            c.drawRect(Math.max(0, left), 0, Math.min(w, left + 0.3f * w), getHeight(), paint);
        }
    }

    private static final class Toggle {
        Ui.Switch track;
        TextView word;
        View row;        // read out as "<title>: on" or "off"
        String title;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        language = Tr.code();
        // Decided before anything can confirm a car: an install with a confirmed car skips the first start.
        Prefs.firstRunDone(this);
        box = new CanBox(this, this);
        narrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
        setContentView(buildUi());
        LogFile.append(this, "app opened, version " + versionName() + ", android " + Build.VERSION.RELEASE
                + " (sdk " + Build.VERSION.SDK_INT + "), " + Build.MODEL + ", " + display() + ", "
                + DeviceWatch.facts(this) + ", " + CarProfile.describe(DeviceWatch.vendorCarVersion(this)) + " (car app: " + DeviceWatch.vendorCarKind(this) + ")");
        watch = new DeviceWatch(this, this);
        watch.start();
        render();
    }

    @Override
    protected void onDestroy() {
        stopAnimations();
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
        // The Language setting changed in Settings.
        if (!language.equals(Tr.code())) {
            recreate();
            return;
        }
        link = LINK_WAITING;
        result = "";
        sendFailure = Problem.SENT_OR_NONE;
        snap = true;
        resumed = true;
        twUtilBlocked = false;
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
        boolean askSetup = !fromOwnScreen
                && (!Prefs.firstRunDone(this) || CanBox.setupDecision(this) == CarSetup.ASK);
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
        if (BootService.onRunningChanged == rerender) BootService.onRunningChanged = null;
        if (Prefs.onAssumedChanged == assumedChanged) Prefs.onAssumedChanged = null;
        if (Telemetry.onChange == shareChanged) Telemetry.onChange = null;
        manual.pause();
        box.close();
        opened = false;
        handler.removeCallbacks(endFailFlash);
        failFlash = false;
        resumed = false;
        stopAnimations();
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
            showFailure(Tr.t("Could not send to the car. Nothing sent."), Problem.REFUSED);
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
        if (line.startsWith("TWUtil unavailable")) twUtilBlocked = true;
        // The beta link learns the car only after it opens; the card must follow at once.
        if (line.startsWith("beta: ")) render();
    }

    private void showResult(String text, int color) {
        result = text;
        resultColor = color;
        sendFailure = Problem.SENT_OR_NONE;
        render();
    }

    /** Nothing went out: the symbol flashes the failure colour and shakes, and the panel offers a retry. */
    private void showFailure(String text, int kind) {
        result = text;
        resultColor = WARN;
        sendFailure = kind;
        failFlash = true;
        handler.removeCallbacks(endFailFlash);
        handler.postDelayed(endFailFlash, FAIL_FLASH_MS);
        if (Motion.on(this)) {
            if (shake != null) shake.end();
            float u = density;
            shake = ObjectAnimator.ofFloat(ringFrame, "translationX", 0, -6 * u, 6 * u, -3 * u, 3 * u, 0);
            shake.setDuration(360);
            shake.start();
        }
        render();
    }

    private void stopAnimations() {
        if (ring != null) {
            ring.cancelHold();
            ring.stop();
        }
        if (pendingBar != null) pendingBar.run(false);
        if (shake != null) shake.end();
        shake = null;
        if (assumedWord != null) {
            assumedWord.animate().cancel();
            assumedWord.setAlpha(1f);
        }
        if (stateTag != null) {
            stateTag.animate().cancel();
            stateTag.setAlpha(1f);
        }
        if (switchTime != null) {
            switchTime.animate().cancel();
            switchTime.setAlpha(1f);
        }
        if (panel != null) {
            panel.animate().cancel();
            panel.setAlpha(1f);
            panel.setTranslationY(0);
        }
        if (ringFrame != null) ringFrame.setTranslationX(0);
    }

    private void flash(String message) {
        note = message;
        handler.removeCallbacks(clearNote);
        handler.postDelayed(clearNote, NOTE_MS);
        render();
    }

    /** A tap would send now: the checks of {@link ManualSwitch#tap}. */
    private boolean canSendNow() {
        return !manual.pending() && !BootService.running && shownLink() != LINK_DOWN
                && CanBox.setupDecision(this) != CarSetup.ASK;
    }

    /** An overlay over the window: Android drops the rest of a touch, so a hold must not run on without its end. */
    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        int obscured = android.view.MotionEvent.FLAG_WINDOW_IS_OBSCURED
                | (Build.VERSION.SDK_INT >= 29 ? android.view.MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED : 0);
        if (ring != null && ((e.getFlags() & obscured) != 0
                || e.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL)) {
            ring.cancelHold();
        }
        return super.dispatchTouchEvent(e);
    }

    private void onSwitchTap() {
        int action = manual.tap(BootService.running, shownLink() == LINK_DOWN);
        if (action == ManualSwitch.NOTHING) return;
        if (action == ManualSwitch.NO_LINK) {
            flash(CanBox.setupDecision(this) == CarSetup.ASK ? Tr.t("Confirm your car first. Nothing sent.")
                    : Tr.t("Not connected to the car. Nothing sent."));
            return;
        }
        note = null;
        handler.removeCallbacks(clearNote);
        result = "";
        sendFailure = Problem.SENT_OR_NONE;
        box.query();
        handler.postDelayed(phaseTimeout, ManualSwitch.ANSWER_MS);
        render();
    }

    private void toggleBoot() {
        setAutomatic(this, !Prefs.applyAtBoot(this));
        render();
    }

    /** Switch off at engine start, from any screen: stores it, logs it and starts or stops the watch service. */
    static void setAutomatic(Context c, boolean on) {
        Prefs.setApplyAtBoot(c, on);
        LogFile.append(c, on ? "automatic switch on" : "automatic switch off");
        if (on) {
            WatchService.start(c, PowerWatch.BY_APP);
        } else {
            c.stopService(new Intent(c, WatchService.class));
            Prefs.assumedEnd(c, "automatic switch off");
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // A dialog or an overlay took the screen: a hold on the symbol must not go on behind it.
        if (!hasFocus && ring != null) ring.cancelHold();
        if (!hasFocus || !setupPending) return;
        setupPending = false;
        if (!Prefs.firstRunDone(this) || CanBox.setupDecision(this) == CarSetup.ASK) openSetup();
    }

    /** The first start until it is done, the car setup after that. */
    private void openSetup() {
        openOwn(Prefs.firstRunDone(this) ? SetupActivity.class : FirstRunActivity.class);
    }

    private void openOwn(Class<? extends Activity> screen) {
        openOwn(new Intent(this, screen));
    }

    private void openOwn(Intent intent) {
        fromOwnScreen = true;
        startActivity(intent);
    }

    /** The panel's one fix. A send goes through the same path as the button. */
    private void onFix() {
        Problem p = problem;
        if (p == null) return;
        if (p.fix == Problem.FIX_SEND) {
            onSwitchTap();
        } else if (p.fix == Problem.FIX_SETUP) {
            openSetup();
        } else if (p.fix == Problem.FIX_CHANGE_BOX) {
            openOwn(new Intent(this, SetupActivity.class).putExtra(SetupActivity.EXTRA_CHANGE, true));
        } else if (p.fix == Problem.FIX_WITHOUT_ADB) {
            openOwn(new Intent(this, SettingsActivity.class).putExtra(SettingsActivity.EXTRA_ROW,
                    SettingsActivity.ROW_WITHOUT_ADB));
        } else if (p.fix == Problem.FIX_AUTO_ON) {
            setAutomatic(this, true);
            render();
        } else if (p.fix == Problem.FIX_BACKGROUND_START) {
            openOwn(new Intent(this, SettingsActivity.class).putExtra(SettingsActivity.EXTRA_ROW,
                    SettingsActivity.ROW_BACKGROUND_START));
        } else {
            openHelp(p.help);
        }
    }

    private void openHelp(String section) {
        openOwn(new Intent(this, HelpActivity.class).putExtra(HelpActivity.EXTRA_SECTION, section));
    }

    /**
     * The first start asks this; the dialog only catches an answer it did not get, in a build that can share
     * diagnostics. Nothing is sent before an answer.
     */
    private void askAboutDiagnostics() {
        if (!FirstRun.askDiagnostics(Prefs.firstRunDone(this), Telemetry.configured(), Prefs.telemetryAnswered(this))
                || askingAboutDiagnostics) return;
        askingAboutDiagnostics = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(consentTitle())
                .setMessage(consentText())
                .setCancelable(false)
                .setPositiveButton(Tr.t("Share"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        askingAboutDiagnostics = false;
                        setTelemetry(true);
                    }
                })
                .setNegativeButton(Tr.t("Don't share"), new DialogInterface.OnClickListener() {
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
        applyTelemetry(this, on);
        renderBoot();
        renderFooter();
    }

    /** The answer to the diagnostics question, from the dialog or the first start. */
    static void applyTelemetry(Context c, boolean on) {
        Prefs.setTelemetry(c, on);
        if (on) {
            LogFile.append(c, "diagnostics sharing on");
        } else {
            LogFile.append(c, "diagnostics sharing off");
            Telemetry.clear(c);
        }
        UpdateJob.schedule(c, false);
        Telemetry.refresh(c);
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
        if (!resumed) snap = true;
        boolean setup = CanBox.setupDecision(this) == CarSetup.ASK;
        boolean unsupported = !setup && box.unsupported() != null;
        int shown = setup ? LINK_DOWN : shownLink();
        renderLink(setup, unsupported, shown);

        boolean bootBusy = BootService.running;
        long last = Prefs.lastSwitchAt(this);
        boolean lastAtBoot = Prefs.lastSwitchAtBoot(this);
        Feedback f = Feedback.of(note, bootBusy, result, manual.pending(), shown == LINK_DOWN, setup, unsupported,
                Prefs.bootSwitchFailed(this), last, lastAtBoot);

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

        switchButton.setText(pending ? Tr.t("Sending…") : Tr.t("Switch stop-start"));
        int buttonColor = usable ? TEXT : DISABLED_TEXT;
        switchButton.setTextColor(buttonColor);
        if (changed(switchBox, usable)) switchBox.setBackgroundDrawable(usable ? Ui.primary(this) : Ui.neutral(this));
        // Holding the symbol does what the button does, so only while the button can send.
        ring.setEnabled(usable);
        boolean subShown = assumed != AssumedState.UNKNOWN && !pending && !bootBusy;
        switchSub.setVisibility(subShown ? View.VISIBLE : View.GONE);
        switchSub.setText(assumed == AssumedState.ON ? Tr.t("Turns it OFF") : Tr.t("Turns it ON"));
        switchSub.setTextColor(buttonColor);
        switchBox.setContentDescription(switchButton.getText() + (subShown ? ". " + switchSub.getText() : "")
                + (usable || pending ? "" : ". " + Tr.t("Cannot send now")));

        int stateColor = StateRing.color(assumed);
        boolean down = shown == LINK_DOWN;
        ring.setDim(down);
        String source = assumed == AssumedState.UNKNOWN ? ""
                : reported != null ? Tr.t("Read from the car.") : sent ? Tr.t("From the switch sent.") : Tr.t("Assumed.");
        String tag = assumed == AssumedState.UNKNOWN ? null
                : reported != null ? "FROM THE CAR" : sent ? "SENT" : "ASSUMED";
        int tint = failFlash ? LINK_BAD : manual.phase() == ManualSwitch.AWAIT_FRAME ? TEXT : 0;
        boolean confirmed = "SENT".equals(shownTag) && "FROM THE CAR".equals(tag);
        if (snap) {
            ring.show(assumed, tint);
        } else if (assumed != shownState || confirmed) {
            ring.transition(assumed, tint, last != shownLast && assumed != shownState, confirmed);
        } else if (tint != shownTint) {
            ring.tint(tint, tint != 0 ? 160 : 320);
        }
        if (!snap && last != shownLast && last != 0 && lastAtBoot) {
            autoNote = Tr.t("Switched off at engine start");
            handler.removeCallbacks(clearAutoNote);
            handler.postDelayed(clearAutoNote, AUTO_NOTE_MS);
        }
        String word = assumed == AssumedState.ON ? Tr.t("ON") : assumed == AssumedState.OFF ? Tr.t("OFF") : Tr.t("UNKNOWN");
        if (snap || !word.equals(shownWord)) crossfade(assumedWord, word, stateColor, !snap, 120, 200);
        if (tag == null) {
            stateTag.setVisibility(View.GONE);
        } else if (snap || !tag.equals(shownTag)) {
            // SENT is grey, light enough to read at the narrow ring's 12 sp.
            int tagColor = reported != null ? ACCENT : sent ? REASON : WARN;
            stateTag.setBackgroundDrawable(Ui.chip(this, 0, tagColor));
            stateTag.setVisibility(View.VISIBLE);
            crossfade(stateTag, Tr.t(tag), tagColor, !snap && confirmed, 120, 120);
        }
        shownState = assumed;
        shownTag = tag;
        shownTint = tint;
        shownLast = last;
        // The idle line, the last switch of this cycle, moves under the tag; any other line stays where it is.
        String time = f.idle && assumed != AssumedState.UNKNOWN
                ? Feedback.clock(last) + " · " + (lastAtBoot ? Tr.t("automatic") : Tr.t("tap")) : null;
        switchTime.setText(time != null ? time : "");
        switchTime.setVisibility(time != null ? View.VISIBLE : View.GONE);
        if (time != null && !time.equals(shownTime) && !snap && Motion.on(this)) {
            switchTime.setAlpha(0f);
            switchTime.animate().alpha(1f).setDuration(200);
        }
        shownTime = time;
        ring.setContentDescription(Tr.t("Stop-start: {0}.", word) + (source.isEmpty() ? "" : " " + source)
                + (time != null ? " " + Tr.t("Last switch {0}.", time) : ""));

        boolean unknown = reported == null && model == AssumedState.UNKNOWN;
        boolean followed = Prefs.applyAtBoot(this), canFollow = Prefs.canSetAssumed(this);
        Problem p = Problem.of(pending || bootBusy, sendFailure, setup,
                CarSetup.NOT_LISTED.equals(Prefs.setupChoice(this)), unsupported, down, twUtilBlocked,
                Prefs.withoutAdb(this), Prefs.bootSwitchFailed(this), assumed == AssumedState.UNKNOWN, followed,
                canFollow);
        renderPanel(p);

        // The panel says it: its line of the feedback is not repeated below it.
        boolean covered = p != null && p.kind <= Problem.AUTO_FAILED && note == null && !bootBusy && !pending
                && (p.kind == Problem.SEND_FAILED || result.isEmpty());
        String hint = Feedback.hint(assumed, reported != null, sent, usable, followed, canFollow);
        // The time of the last switch belongs beside the tag; the status line keeps the hint, e.g. what to do while unknown.
        String line = time != null || covered || f.idle ? "" : f.text;
        boolean isHint = false;
        String status;
        if (autoNote != null && note == null && !bootBusy) {
            status = autoNote;
            statusLine.setTextColor(ACCENT);
        } else if (!line.isEmpty()) {
            status = line;
            if (f.color != Feedback.KEEP) {
                statusLine.setTextColor(f.color == Feedback.WARN ? WARN : f.color == Feedback.MUTED ? MUTED : resultColor);
            }
        } else if (link == LINK_WAITING && !down) {
            status = Tr.t("Connecting…");
            statusLine.setTextColor(MUTED);
        } else {
            status = hint;
            statusLine.setTextColor(REASON);
            isHint = true;
        }
        // A live region: the same text set again must not be read out again.
        if (!status.contentEquals(statusLine.getText())) statusLine.setText(status);
        statusLine.setVisibility(p != null && isHint ? View.GONE : View.VISIBLE);
        pendingBar.run(manual.phase() == ManualSwitch.AWAIT_FRAME || manual.phase() == ManualSwitch.AWAIT_ECHO);

        boolean free = !pending && !bootBusy && SystemClock.elapsedRealtime() >= reportedAt + HOLD_MS;
        wrongButton.setVisibility(unknown || reported != null ? View.GONE : View.VISIBLE);
        setRow.setVisibility(unknown && reported == null ? View.VISIBLE : View.GONE);
        boolean wrongFree = !unknown && free;
        wrongButton.setEnabled(wrongFree);
        wrongButton.setTextColor(wrongFree ? TEXT : DISABLED_TEXT);
        wrongButton.setBackgroundDrawable(wrongFree ? Ui.neutral(this) : Ui.dashed(this));
        boolean canSet = unknown && free && canFollow;
        // The colours of the state each one sets: white for on, green for off.
        renderOutlined(setOnButton, canSet, ACCENT, ACCENT);
        renderOutlined(setOffButton, canSet, WARN, WARN);
        // Beside a panel there is no room for Started and Stopped greyed out for good.
        slotView.setVisibility(p != null && unknown && !canFollow ? View.GONE : View.VISIBLE);
        snap = false;
        renderBoot();
    }

    /** The link in the header: a dot and a label in the link's colour. SET UP YOUR CAR opens the setup. */
    private void renderLink(boolean setup, boolean unsupported, int shown) {
        String label;
        int color;
        if (setup) {
            label = Tr.t("SET UP YOUR CAR") + " ›";
            color = WARN;
        } else if (unsupported) {
            label = Tr.t("CAR NOT SUPPORTED");
            color = WARN;
        } else if (shown == LINK_LIVE) {
            label = Tr.t("CONNECTED TO CAR");
            color = ACCENT;
        } else if (shown == LINK_DOWN) {
            label = Tr.t("NOT CONNECTED");
            color = LINK_BAD;
        } else {
            label = Tr.t("CONNECTING…");
            color = WARN;
        }
        linkView.setText(label);
        linkView.setTextColor(color);
        if (!changed(linkDot, label)) return;
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        if (shown == LINK_LIVE && !setup && !unsupported) dot.setColor(color);
        else dot.setStroke(dp(2), color);
        linkDot.setBackgroundDrawable(dot);
        linkBox.setContentDescription(Tr.t("Link: {0}", label.replace(" ›", "").toLowerCase(Locale.ROOT))
                + (setup ? ". " + Tr.t("Opens the car setup") : ""));
        linkBox.setClickable(setup);
        linkBox.setBackgroundDrawable(setup ? Ui.ghost(this, false) : null);
    }

    /** True when key differs from what the view was last drawn for: render() runs on every CAN frame. */
    private static boolean changed(View v, Object key) {
        if (key.equals(v.getTag())) return false;
        v.setTag(key);
        return true;
    }

    /** Sets the text and colour, fading the old text out and the new one in when animate. */
    private void crossfade(final TextView v, final String text, final int color, boolean animate, long out,
            final long in) {
        v.animate().cancel();
        if (!animate || !Motion.on(this) || v.getText().length() == 0) {
            v.setAlpha(1f);
            v.setText(text);
            v.setTextColor(color);
            if (v == assumedWord) {
                shownWord = text;
                fitWord();
            }
            return;
        }
        if (v == assumedWord) shownWord = text;
        v.animate().alpha(0f).setDuration(out).withEndAction(new Runnable() {
            @Override
            public void run() {
                v.setText(text);
                v.setTextColor(color);
                if (v == assumedWord) fitWord();
                v.animate().alpha(1f).setDuration(in);
            }
        });
    }

    /** One problem at a time, with its fix; it slides in when it changes. */
    private void renderPanel(Problem p) {
        Problem was = problem;
        problem = p;
        // 432 dp has no room for the panel and the footer: the version line waits until the problem is gone.
        if (footerRow != null) footerRow.setVisibility(p != null && !narrow ? View.GONE : View.VISIBLE);
        if (p == null) {
            panel.setVisibility(View.GONE);
            return;
        }
        boolean same = was != null && was.kind == p.kind && was.fix == p.fix && was.body.equals(p.body);
        if (changed(panel, p.red)) {
            panel.setBackgroundDrawable(Ui.panel(this, p.red));
            panelIcon.setImageDrawable(new HeaderIcon(p.red ? HeaderIcon.BROKEN_LINK : HeaderIcon.ALERT,
                    p.red ? LINK_BAD : WARN, dp(32)));
        }
        panelTitle.setText(p.title);
        panelBody.setText(p.body);
        panelCaption.setText(p.caption != null ? p.caption : "");
        panelCaption.setVisibility(p.caption != null ? View.VISIBLE : View.GONE);
        panelText.setContentDescription(p.spoken());
        panelFix.setText(p.fixLabel);
        boolean help = p.help != null && p.fix != Problem.FIX_HELP;
        panelHelp.setVisibility(help ? View.VISIBLE : View.GONE);
        panelHelp.setContentDescription(Tr.t("Help: {0}", p.title));
        panel.setVisibility(View.VISIBLE);
        if (same || snap || !Motion.on(this)) return;
        panel.animate().cancel();
        panel.setAlpha(0f);
        panel.setTranslationY(12 * density);
        panel.animate().alpha(1f).translationY(0).setDuration(220).setInterpolator(new DecelerateInterpolator());
    }

    private void renderOutlined(TextView button, boolean enabled, int color, int edge) {
        if (!changed(button, enabled)) return;
        button.setEnabled(enabled);
        button.setTextColor(enabled ? color : DISABLED_TEXT);
        button.setBackgroundDrawable(enabled ? Ui.outlined(this, edge) : Ui.dashed(this));
    }

    /** Sets the unknown state to what the user reads on the instrument cluster. Sends nothing to the car. */
    private void onSetTap(int state) {
        long now = SystemClock.elapsedRealtime();
        if (now < reportedAt + HOLD_MS || manual.pending() || BootService.running) return;
        if (!Prefs.setAssumedByHand(this, state)) return;
        // The row turns into "Car shows the other state": a second tap in the same place must not flip it.
        reportedAt = now;
        handler.postDelayed(rerender, HOLD_MS);
        flash(Tr.t("Set by hand. Nothing sent to the car."));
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
        flash(result == Prefs.REPORT_LOGGED ? Tr.t("Noted in the log. Nothing sent to the car.")
                : Tr.t("Changed, but not logged: too many reports today. Nothing sent to the car."));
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
        t.word.setText(on ? Tr.t("On") : Tr.t("Off"));
        t.word.setTextColor(on ? TEXT : MUTED);
        t.row.setContentDescription(t.title + ": " + (on ? Tr.t("on") : Tr.t("off")));
        t.track.setOn(on, true);
    }

    private View buildUi() {
        wordSp = narrow ? 44 : 72;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        addHeader(page);

        switchBox = new FrameLayout(this);
        switchBox.setClickable(true);
        // An overlay from another app must not be able to pass a tap through to the car.
        switchBox.setFilterTouchesWhenObscured(true);
        switchBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canSendNow()) v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                onSwitchTap();
            }
        });
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER);
        switchButton = Ui.text(this, "", 20, TEXT, Ui.medium());
        switchButton.setGravity(Gravity.CENTER);
        labels.addView(switchButton, new LinearLayout.LayoutParams(-2, -2));
        switchSub = Ui.body(this, "", 14, TEXT);
        switchSub.setAlpha(0.75f);
        switchSub.setGravity(Gravity.CENTER);
        labels.addView(switchSub, new LinearLayout.LayoutParams(-2, -2));
        // The shadow takes the bottom 4 dp: the labels centre on the face above it.
        switchBox.addView(labels, new FrameLayout.LayoutParams(-1, -1));
        switchBox.setPadding(0, 0, 0, dp(Ui.shadowDp()));
        pendingBar = new PendingBar(this);
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(-1, dp(3), Gravity.BOTTOM);
        barLp.leftMargin = dp(14);
        barLp.rightMargin = dp(14);
        switchBox.addView(pendingBar, barLp);
        View panelView = buildPanel();

        statusLine = Ui.body(this, "", narrow ? 14 : 16, REASON);
        statusLine.setSingleLine(true);
        statusLine.setEllipsize(TextUtils.TruncateAt.END);
        // Read out when it changes: a result or a note comes while the eyes are on the road.
        statusLine.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        View slot = secondarySlot();
        slotView = slot;

        if (narrow) {
            page.setPadding(dp(16), 0, dp(16), 0);
            page.addView(ringSlot(), new LinearLayout.LayoutParams(-1, dp(160)));
            LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(-1, -2);
            panelLp.topMargin = dp(8);
            page.addView(panelView, panelLp);
            statusLine.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
            statusLp.topMargin = dp(4);
            page.addView(statusLine, statusLp);
            LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(-1, dp(56 + Ui.shadowDp()));
            buttonLp.topMargin = dp(8);
            page.addView(switchBox, buttonLp);
            LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(-1, -2);
            slotLp.topMargin = dp(8);
            page.addView(slot, slotLp);
            LinearLayout.LayoutParams bootLp = new LinearLayout.LayoutParams(-1, -2);
            bootLp.topMargin = dp(12);
            bootSwitch = addBootRow(page, bootLp);
            addFooter(page);
        } else {
            LinearLayout body = new LinearLayout(this);
            // Symbol and controls as one group in the middle, not pushed to the two edges.
            body.setGravity(Gravity.CENTER_HORIZONTAL);
            body.addView(ringSlot(), new LinearLayout.LayoutParams(dp(336), -1));

            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            LinearLayout center = new LinearLayout(this);
            center.setOrientation(LinearLayout.VERTICAL);
            center.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(-1, -2);
            panelLp.bottomMargin = dp(4);
            center.addView(panelView, panelLp);
            LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
            statusLp.topMargin = dp(4);
            center.addView(statusLine, statusLp);
            LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(-1, dp(64 + Ui.shadowDp()));
            buttonLp.topMargin = dp(10);
            center.addView(switchBox, buttonLp);
            LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(-1, -2);
            slotLp.topMargin = dp(8);
            center.addView(slot, slotLp);
            right.addView(center, new LinearLayout.LayoutParams(-1, 0, 1f));
            bootSwitch = addBootRow(right, new LinearLayout.LayoutParams(-1, -2));
            addFooter(right);

            // At most 560 dp of controls, less on a window just over Ui.NARROW_DP.
            Ui.MaxWidth rightColumn = new Ui.MaxWidth(this, dp(560 + 48));
            rightColumn.setPadding(dp(48), dp(4), 0, 0);
            rightColumn.addView(right, new FrameLayout.LayoutParams(-1, -1));
            body.addView(rightColumn, new LinearLayout.LayoutParams(0, -1, 1f));
            page.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
        }

        // Only a guard: the wide layout fits the screen, the narrow one scrolls below the fold.
        ScrollView root = new ScrollView(this);
        root.setBackgroundDrawable(Ui.page());
        root.setFillViewport(true);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        // The window's real width decides: split screen does not always come with a new configuration.
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != narrow) {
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

    /**
     * The stop-start symbol on its glow, with the state word, the tag and the time of the last switch: under it when
     * wide, beside it when narrow.
     */
    private View ringSlot() {
        LinearLayout slot = new LinearLayout(this);
        slot.setOrientation(narrow ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        slot.setGravity(Gravity.CENTER);
        ringFrame = slot;
        ring = new StateRing(this);
        ring.setWide(!narrow);
        ring.setListener(new StateRing.Listener() {
            @Override
            public void onHeld() {
                onSwitchTap();
            }
        });
        slot.addView(ring, narrow ? new LinearLayout.LayoutParams(dp(160), -1)
                : new LinearLayout.LayoutParams(-1, dp(204)));

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setGravity(narrow ? Gravity.LEFT : Gravity.CENTER_HORIZONTAL);
        // Read out once, by the symbol.
        words.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        assumedWord = Ui.text(this, "", wordSp, TEXT, Ui.condensedBold());
        assumedWord.setIncludeFontPadding(false);
        assumedWord.setSingleLine(true);
        assumedWord.setGravity(narrow ? Gravity.LEFT : Gravity.CENTER);
        assumedWord.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                fitWord();
            }
        });
        // Wide, no wider than the symbol: a long word such as UNKNOWN shrinks instead of dwarfing it.
        words.addView(assumedWord, new LinearLayout.LayoutParams(narrow ? -1 : dp(190), -2));
        stateTag = Ui.text(this, "", narrow ? 12 : 14, MUTED, Ui.medium());
        stateTag.setLetterSpacing(0.08f);
        stateTag.setSingleLine(true);
        stateTag.setPadding(dp(10), dp(2), dp(10), dp(2));
        stateTag.setVisibility(View.GONE);
        switchTime = Ui.body(this, "", 14, MUTED);
        switchTime.setSingleLine(true);
        switchTime.setVisibility(View.GONE);
        LinearLayout tags = new LinearLayout(this);
        tags.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        tags.setGravity(Gravity.CENTER_VERTICAL);
        tags.addView(stateTag, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(-2, -2);
        if (narrow) timeLp.topMargin = dp(4);
        else timeLp.leftMargin = dp(10);
        tags.addView(switchTime, timeLp);
        LinearLayout.LayoutParams tagsLp = new LinearLayout.LayoutParams(-2, -2);
        tagsLp.topMargin = dp(narrow ? 4 : 8);
        words.addView(tags, tagsLp);
        slot.addView(words, narrow ? new LinearLayout.LayoutParams(0, -2, 1f)
                : new LinearLayout.LayoutParams(dp(300), -2));
        return slot;
    }

    /**
     * The wrong-state panel: a drawn icon, the title and body read out as one, the fix and a Help link. Wide, the
     * buttons sit on the right so the panel stays short; narrow, everything stacks.
     */
    private View buildPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(14), dp(10), dp(14), dp(8));
        panel.setVisibility(View.GONE);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.TOP);
        panelIcon = new ImageView(this);
        panelIcon.setScaleType(ImageView.ScaleType.CENTER);
        panelIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        head.addView(panelIcon, new LinearLayout.LayoutParams(dp(32), dp(32)));
        panelText = new LinearLayout(this);
        panelText.setOrientation(LinearLayout.VERTICAL);
        panelText.setFocusable(true);
        panelText.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        panelText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        panelTitle = Ui.text(this, "", narrow ? 20 : 22, TEXT, Ui.medium());
        panelBody = Ui.body(this, "", 16, REASON);
        panelBody.setLineSpacing(0, 1.1f);
        panelCaption = Ui.body(this, "", 14, MUTED);
        for (TextView t : new TextView[]{panelTitle, panelBody, panelCaption}) {
            t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            panelText.addView(t, new LinearLayout.LayoutParams(-1, -2));
        }
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, -2, 1f);
        textLp.leftMargin = dp(12);
        head.addView(panelText, textLp);

        panelFix = Ui.text(this, "", narrow ? 18 : 16, TEXT, Ui.medium());
        panelFix.setGravity(Gravity.CENTER);
        panelFix.setMaxLines(2);
        panelFix.setPadding(dp(16), 0, dp(16), dp(Ui.shadowDp()));
        panelFix.setBackgroundDrawable(Ui.primary(this));
        // An overlay from another app must not be able to pass a tap through to the car.
        panelFix.setFilterTouchesWhenObscured(true);
        panelFix.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (problem != null && problem.fix == Problem.FIX_SEND && canSendNow()) {
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                }
                onFix();
            }
        });
        panelHelp = Ui.text(this, Tr.t("Help"), 16, TEXT, Ui.medium());
        panelHelp.setGravity(Gravity.CENTER);
        panelHelp.setPadding(dp(14), 0, dp(14), 0);
        panelHelp.setBackgroundDrawable(Ui.ghost(this, false));
        panelHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (problem != null) openHelp(problem.help);
            }
        });

        if (narrow) {
            panel.addView(head, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams fixLp = new LinearLayout.LayoutParams(-1, dp(56 + Ui.shadowDp()));
            fixLp.topMargin = dp(10);
            panel.addView(panelFix, fixLp);
            panel.addView(panelHelp, new LinearLayout.LayoutParams(-1, dp(48)));
        } else {
            panel.addView(head, new LinearLayout.LayoutParams(0, -2, 1f));
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.VERTICAL);
            actions.setGravity(Gravity.CENTER_HORIZONTAL);
            panelFix.setMaxWidth(dp(220));
            panelFix.setMinWidth(dp(120));
            actions.addView(panelFix, new LinearLayout.LayoutParams(-2, dp(56 + Ui.shadowDp())));
            actions.addView(panelHelp, new LinearLayout.LayoutParams(-2, dp(48)));
            LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-2, -2);
            actionsLp.leftMargin = dp(12);
            panel.addView(actions, actionsLp);
        }
        return panel;
    }

    /** The title, the link and the Help and Settings buttons, over a 1 dp line. */
    private void addHeader(LinearLayout page) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(narrow ? 0 : 32), 0, dp(narrow ? 0 : 24), 0);
        TextView title = Ui.text(this, "NO START-STOP", narrow ? 16 : 20, TEXT, Ui.medium());
        title.setLetterSpacing(0.12f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        linkBox = new LinearLayout(this);
        linkBox.setGravity(Gravity.CENTER_VERTICAL);
        linkBox.setPadding(dp(10), 0, dp(10), 0);
        linkBox.setMinimumHeight(dp(48));
        linkDot = new View(this);
        linkBox.addView(linkDot, new LinearLayout.LayoutParams(dp(12), dp(12)));
        linkView = Ui.text(this, "", 14, MUTED, Ui.medium());
        linkView.setLetterSpacing(0.06f);
        linkView.setSingleLine(true);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-2, -2);
        labelLp.leftMargin = dp(8);
        linkBox.addView(linkView, labelLp);
        linkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CanBox.setupDecision(MainActivity.this) == CarSetup.ASK) openSetup();
            }
        });
        header.addView(linkBox, new LinearLayout.LayoutParams(-2, dp(48)));

        View help = headerIcon(Tr.t("Open Help"), HeaderIcon.HELP);
        help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(HelpActivity.class);
            }
        });
        View settings = headerIcon(Tr.t("Open Settings"), HeaderIcon.SETTINGS);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(SettingsActivity.class);
            }
        });
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        helpLp.leftMargin = dp(narrow ? 0 : 8);
        header.addView(help, helpLp);
        header.addView(settings, new LinearLayout.LayoutParams(dp(48), dp(48)));
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(narrow ? 48 : 56)));
        page.addView(Ui.line(this), new LinearLayout.LayoutParams(-1, 1));
    }

    private View headerIcon(String description, int icon) {
        ImageView v = new ImageView(this);
        v.setImageDrawable(new HeaderIcon(icon, TEXT, dp(22)));
        v.setScaleType(ImageView.ScaleType.CENTER);
        v.setBackgroundDrawable(Ui.ghost(this, true));
        v.setContentDescription(description);
        v.setClickable(true);
        return v;
    }

    /** The version and the credit; a failed diagnostics send on the right, which opens Settings. */
    private void addFooter(LinearLayout column) {
        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView by = Ui.body(this, Tr.t("{0} · by Lleïr Borràs", Version.label(versionName())), 14, MUTED);
        by.setSingleLine(true);
        by.setEllipsize(TextUtils.TruncateAt.END);
        footer.addView(by, new LinearLayout.LayoutParams(0, -2, 1f));
        footerFail = Ui.body(this, "", 14, WARN);
        footerFail.setSingleLine(true);
        footerFail.setGravity(Gravity.CENTER_VERTICAL);
        footerFail.setPadding(dp(12), 0, dp(4), 0);
        footerFail.setVisibility(View.GONE);
        footerFail.setBackgroundDrawable(Ui.ghost(this, false));
        footerFail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openOwn(SettingsActivity.class);
            }
        });
        footer.addView(footerFail, new LinearLayout.LayoutParams(-2, -1));
        footerRow = footer;
        column.addView(footer, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    /** Switch off at engine start: a compact row with a drawn switch on the right; the whole row is tappable. */
    private Toggle addBootRow(LinearLayout column, LinearLayout.LayoutParams lp) {
        String title = Tr.t("Switch off at engine start");
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(6), dp(16), dp(6 + Ui.shadowDp()));
        card.setBackgroundDrawable(Ui.pressableCard(this));
        card.setClickable(true);
        card.setMinimumHeight(dp(60 + Ui.shadowDp()));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleBoot();
            }
        });
        LinearLayout label = new LinearLayout(this);
        label.setOrientation(LinearLayout.VERTICAL);
        TextView name = Ui.text(this, title, narrow ? 16 : 18, TEXT, Ui.medium());
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        label.addView(name);
        TextView hint = Ui.body(this, Tr.t("One switch each time the engine starts."), 14, MUTED);
        hint.setSingleLine(true);
        hint.setEllipsize(TextUtils.TruncateAt.END);
        label.addView(hint);
        card.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        Toggle t = new Toggle();
        t.row = card;
        t.title = title;
        t.word = Ui.text(this, Tr.t("Off"), 16, MUTED, Ui.medium());
        t.word.setGravity(Gravity.RIGHT);
        t.word.setMinWidth(dp(32));
        LinearLayout.LayoutParams wordLp = new LinearLayout.LayoutParams(-2, -2);
        wordLp.leftMargin = dp(12);
        card.addView(t.word, wordLp);
        t.track = new Ui.Switch(this);
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(dp(52), dp(30));
        trackLp.leftMargin = dp(10);
        card.addView(t.track, trackLp);
        column.addView(card, lp);
        return t;
    }

    /** "Car shows the other state", or Started and Stopped while the state is unknown, in the same place. */
    private View secondarySlot() {
        FrameLayout slot = new FrameLayout(this);
        wrongButton = Ui.text(this, Tr.t("Car shows the other state"), 16, TEXT, Ui.medium());
        wrongButton.setGravity(Gravity.CENTER);
        wrongButton.setPadding(0, 0, 0, dp(Ui.shadowDp()));
        wrongButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onWrongTap();
            }
        });
        slot.addView(wrongButton, new FrameLayout.LayoutParams(-1, dp(56)));

        setRow = new LinearLayout(this);
        setOnButton = setButton(Tr.t("Started"), AssumedState.ON);
        setOffButton = setButton(Tr.t("Stopped"), AssumedState.OFF);
        setRow.addView(setOnButton, new LinearLayout.LayoutParams(0, -1, 1f));
        LinearLayout.LayoutParams offLp = new LinearLayout.LayoutParams(0, -1, 1f);
        offLp.leftMargin = dp(8);
        setRow.addView(setOffButton, offLp);
        slot.addView(setRow, new FrameLayout.LayoutParams(-1, dp(64)));
        return slot;
    }

    private TextView setButton(String label, final int state) {
        TextView b = Ui.text(this, label, 18, MUTED, Ui.medium());
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, dp(Ui.shadowDp()));
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onSetTap(state);
            }
        });
        return b;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
