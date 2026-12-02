package com.furgo.nostartstop;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** What the controls and the status lines of the main screen mean. Text only, readable with no network. */
public class HelpActivity extends Activity {
    /** A {@link Problem} Help section to scroll to. */
    static final String EXTRA_SECTION = "section";
    private static final int TEXT = Ui.TEXT;
    private static final int MUTED = Ui.MUTED;
    private static final int ACCENT = Ui.ACCENT;
    private static final int WARN = Ui.WARN;
    private static final int OFF_EDGE = 0xFF5B6678;

    private float density;
    private boolean narrow;
    private String section;   // the section to show first, once
    private final Map<String, View> sections = new HashMap<String, View>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density = getResources().getDisplayMetrics().density;
        narrow = getResources().getConfiguration().screenWidthDp < Ui.NARROW_DP;
        if (savedInstanceState == null) section = getIntent().getStringExtra(EXTRA_SECTION);
        setContentView(build());
    }

    private View build() {
        sections.clear();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(narrow ? 16 : 32), 0, dp(narrow ? 16 : 32), dp(16));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = Ui.text(this, Tr.t("HELP"), narrow ? 16 : 20, TEXT, Ui.medium());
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
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(64)));

        // One column of text, at most 640 dp wide, centred on a wide screen.
        LinearLayout column = column();
        stateCard(column);
        panel(column);
        carSetup(column);
        engineStart(column);
        backgroundStart(column);
        if (Telemetry.configured()) {
            diagnostics(column);
            sharing(column);
        }
        logCard(column);
        updates(column);
        troubleshooting(column);
        car(column);
        headUnit(column);

        TextView by = Ui.body(this, Tr.t("No Start-Stop {0}, by Lleïr Borràs", MainActivity.versionName(this))
                + "\ngithub.com/lleirborras/android-start-stop", 14, MUTED);
        by.setGravity(Gravity.CENTER);
        by.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams byLp = new LinearLayout.LayoutParams(-1, -2);
        byLp.topMargin = dp(20);
        column.addView(by, byLp);
        Ui.MaxWidth limit = new Ui.MaxWidth(this, dp(640));
        limit.addView(column, new FrameLayout.LayoutParams(-1, -2));
        FrameLayout centre = new FrameLayout(this);
        centre.addView(limit, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_HORIZONTAL));
        page.addView(centre, new LinearLayout.LayoutParams(-1, -2));

        final ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundDrawable(Ui.page());
        scroll.addView(page, new FrameLayout.LayoutParams(-1, -2));
        // The window's real width decides: split screen does not always come with a new configuration.
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r > l && (r - l < dp(Ui.NARROW_DP)) != narrow) {
                    narrow = !narrow;
                    scroll.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()) setContentView(build());
                        }
                    });
                }
            }
        });
        final View target = section != null ? sections.get(section) : null;
        if (target != null) {
            section = null;
            scroll.post(new Runnable() {
                @Override
                public void run() {
                    Rect r = new Rect();
                    target.getDrawingRect(r);
                    scroll.offsetDescendantRectToMyCoords(target, r);
                    scroll.scrollTo(0, Math.max(0, r.top - dp(8)));
                }
            });
        }
        return scroll;
    }

    private void stateCard(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Stop-start symbol"), null);
        para(card, Tr.t("The car does not report whether stop-start is on. The app works it out: the car turns stop-start on "
                + "at every engine start, and each switch sent flips it. That is why the screen tags it ASSUMED. "
                + "The instrument cluster is always right."));
        item(card, Tr.t("OFF / ON / UNKNOWN"), Tr.t("The stop-start symbol, the \"A\" in a circular arrow, on a soft glow: "
                + "green for ON and amber, struck through, for OFF, as the instrument cluster shows it; a dashed grey "
                + "ring with \"?\" for UNKNOWN. The word beside it takes the same colour. The symbol is dimmed while "
                + "the app cannot reach the car."));
        item(card, Tr.t("The tag and the time"), Tr.t("Under the word. ASSUMED: what the app works out. FROM THE CAR: read back "
                + "from the car (beta profiles). SENT: a switch went out while the app did not follow the ignition, "
                + "so the screen shows what that switch implies until the next ignition off. Beside the tag: the time "
                + "of the last switch in this ignition cycle, and whether it was automatic or a tap."));
        item(card, Tr.t("UNKNOWN"), Tr.t("The app did not follow the ignition: Switch off at engine start is off, the ignition "
                + "was switched off, the head unit restarted, or the app gets no power messages from the head unit."));
        item(card, Tr.t("Switch stop-start"), Tr.t("Sends one switch to the car, the same command as the car's own menu. Check "
                + "the instrument cluster after it. Under its label: what a tap does, Turns it OFF or Turns it ON. "
                + "While it waits for the car it says Sending… with an amber bar along its bottom."));
        item(card, Tr.t("Hold the symbol"), Tr.t("Touch and hold the symbol for under a second to switch, the same as the "
                + "button: a thin circle fills around it while you hold. Let go early and nothing is sent. A short tap does "
                + "nothing."));
        item(card, Tr.t("The line above the button"), Tr.t("One line: what just happened, such as Sent at 14:50, or what to do "
                + "next."));
        item(card, Tr.t("Started / Stopped"), Tr.t("Shown while the state is unknown. Tap what the instrument cluster shows: "
                + "Started if stop-start is on, Stopped if it is off. Sends nothing to the car. Greyed out while the app "
                + "cannot follow the ignition."));
        item(card, Tr.t("Car shows the other state"), Tr.t("Tap it when the instrument cluster disagrees with the screen. It flips "
                + "the shown state and writes a line to the log, up to a daily limit. Sends nothing to the car."));
    }

    private void panel(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("When something is wrong"), null);
        para(card, Tr.t("A panel above the button says what keeps stop-start from being switched off, with one button "
                + "that fixes it. One problem shows at a time, the most pressing first. Help in the panel opens the "
                + "part of this screen about it."));
        item(card, Tr.t("Confirm your car first"), Tr.t("Set up your car opens the car setup."));
        item(card, Tr.t("This car is not supported"), Tr.t("Change CAN box opens the car setup."));
        item(card, Tr.t("Cannot reach the car"), Tr.t("Red. Try Beta: reach the car without adb opens that switch in Settings. "
                + "When it is already on, or the link failed some other way, the button opens this help instead."));
        item(card, Tr.t("Switch not sent"), Tr.t("Red. A tap's switch never went out. Try again sends it again."));
        item(card, Tr.t("Automatic switch failed"), Tr.t("Switch now sends one switch, the same as the button."));
        item(card, Tr.t("Automatic switching is off"), Tr.t("Turn on switches on Switch off at engine start."));
        item(card, Tr.t("Cannot see the ignition"), Tr.t("Background start opens that switch in Settings."));
    }

    private void carSetup(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Your car"), Problem.HELP_CAR);
        para(card, Tr.t("The app sends nothing to the car until you confirm which car it is. It asks once after it is "
                + "installed or updated, again when the head unit's CAN box setting changes, and when a stable "
                + "release replaces a beta whose untested CAN box it does not offer."));
        item(card, Tr.t("First start"), Tr.t("A new install opens a short guide: what the app does, your car's CAN box, "
                + "Switch off at engine start (on by default) with Background start, and, in builds that can share "
                + "diagnostics, the diagnostics question. Back goes one step back; Skip only passes the welcome and "
                + "the automatic step. Left before Done, it opens again the next time you open the app."));
        item(card, Tr.t("SET UP YOUR CAR"), Tr.t("Shown in amber at the top until you confirm; tap it to open the car setup. The "
                + "switch button is grey and nothing is sent, also not at engine start."));
        item(card, Tr.t("My car is not listed"), Tr.t("Confirm: send nothing. The app sends nothing and shows CAR NOT SUPPORTED."));
        item(card, Tr.t("Not now"), Tr.t("Closes the setup and sends nothing. The top keeps saying SET UP YOUR CAR. Opened "
                + "from Settings it reads Cancel and keeps the CAN box you had."));
        item(card, Tr.t("The CAN box cards"), Tr.t("One card per CAN box, with your last pick or the box the head unit reports "
                + "selected. The box the head unit reports, if this build offers it, comes first; it is tagged MATCHES "
                + "THIS HEAD UNIT when the head unit names it. Stable releases "
                + "list only PSA with a Raise box, the one tested on a car (TESTED). Beta builds also list untested "
                + "boxes under BETA · UNTESTED: VW, Honda, Haval and other PSA boxes on Topway units, and PSA with a "
                + "Raise box on FYT or Microntek units. Tap a card, then Confirm."));
        item(card, Tr.t("Use anyway"), Tr.t("Shown instead of Confirm for a box other than the one the head unit reports, with "
                + "a warning beside it. Tap it only if you know the head unit is set up wrong."));
        item(card, Tr.t("Settings"), Tr.t("Opens from the gear at the top of the main screen. Its groups, the most used first: "
                + "AUTOMATIC (Switch off at engine start, Background start), YOUR CAR (the car the head unit reports, "
                + "the confirmed CAN box and Change CAN box, which opens the same cards), DIAGNOSTICS (Share "
                + "diagnostics, Show log, Record car data), UPDATES (the update checks and the Beta program), BETA and "
                + "LANGUAGE (System default follows the head unit's language; or pick one of the app's seven)."));
    }

    private void engineStart(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Switch off at engine start"), Problem.HELP_ENGINE);
        para(card, Tr.t("The car turns stop-start on at every engine start. With this on, the app sends one switch after "
                + "each engine start, which turns it off. Turn it on or off on the main screen, or in Settings under "
                + "AUTOMATIC."));
        item(card, Tr.t("When it sends"), Tr.t("Once the engine runs: a battery reading of 13.0 V or more, at least 5 seconds "
                + "after the start. One switch per engine start, and none if you already switched from the screen "
                + "since that start. Nothing is sent if the engine is not seen running within 3 minutes."));
        item(card, Tr.t("The app must be running"), Tr.t("The head unit stops the app at ignition off. At ignition on it "
                + "reopens only the app that was on screen. Leave this app on screen, or turn Background start on."));
        item(card, Tr.t("The notification"), Tr.t("While it is on, a background service follows the ignition and shows a "
                + "silent notification, \"Watching for engine start\"."));
        item(card, Tr.t("A battery charger"), Tr.t("A charger that holds the battery at 13.0 V or more with the engine off can "
                + "make the app send one switch it should not."));
        item(card, Tr.t("Automatic switch failed"), Tr.t("The switch could not be sent: the head unit refused it, or there was no "
                + "link to the car within 30 seconds. It is not tried again until the next engine start. The panel "
                + "stays until you switch from the screen; Switch now sends one."));
    }

    private void headUnit(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("This head unit"), null);
        DisplayMetrics m = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(m);
        item(card, Tr.t("App version"), MainActivity.versionName(this));
        item(card, "Android", Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")");
        item(card, Tr.t("Model"), Build.MODEL);
        item(card, Tr.t("Display"), m.widthPixels + " x " + m.heightPixels + ", " + m.densityDpi + " dpi");
        item(card, Tr.t("Background start"), !StartListener.available(this) ? Tr.t("Not allowed by this head unit.")
                : StartListener.enabled(this) ? Tr.t("On") : Tr.t("Off"));
    }

    private void car(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Nothing changes in the car"), null);
        para(card, Tr.t("The app changes nothing in the car: no coding and no wiring. It sends the command the car's own "
                + "settings menu sends. Turn Switch off at engine start off, or uninstall the app, and the car behaves as it "
                + "left the factory."));
    }

    private void sharing(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("What Share diagnostics sends"), null);
        para(card, Tr.t("Nothing is sent before you answer the question in the first start, and nothing while the switch "
                + "is off."));
        item(card, Tr.t("With each log line"), Tr.t("The line itself, the app version, the Android SDK level, the head unit's "
                + "model name and a random id made for this install. The id is not tied to you or to the vehicle."));
        item(card, Tr.t("With Record car data on"), Tr.t("The log, and so what is sent, also holds raw car data that may "
                + "include vehicle details."));
        item(card, Tr.t("Switching it off"), Tr.t("Discards the lines not sent yet and forgets the random id."));
    }

    private void logCard(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("The log"), null);
        para(card, Tr.t("The commands sent, the car's status frames, what the automatic switch saw and did, the assumed "
                + "state, boot, screen, shutdown and network events, and errors."));
        item(card, Tr.t("Show log"), Tr.t("In Settings, under DIAGNOSTICS. Opens the last 200 lines, the newest at the bottom. It "
                + "follows new lines while you are at the bottom. Lines about a failure or an error are amber."));
        item(card, Tr.t("Share"), Tr.t("On the Log screen. Sends the whole log as a .txt file to an app you pick, for example "
                + "Bluetooth or Quick Share to your phone. Nothing leaves the head unit without this tap or the next one."));
        item(card, Tr.t("Save to Download"), Tr.t("On the Log screen, Android 10 and later. Writes the whole log to "
                + "Download/nostartstop-<date>-<time>.log on the head unit's storage. Lines about a failure have an "
                + "amber bar beside them."));
        item(card, Tr.t("Record car data"), Tr.t("Off by default. Also logs the raw frames from the car, engine and vehicle "
                + "speed, battery voltage and the head unit's identity. This may include vehicle details such as "
                + "the VIN. Leave it off unless you are asked for it."));
        item(card, Tr.t("Mark actions"), Tr.t("In Settings, under Record car data, while it is on. Tap an action just "
                + "before you do it, then Done just after: the log gets a mark start and a mark done line, so the car "
                + "data around them can be matched to the action. One action at a time; one not marked done within "
                + "60 seconds ends by itself. Turning the key off stops the head unit, so Stop the engine needs no "
                + "Done. Something else takes a short note."));
        item(card, Tr.t("Beta: reach the car without adb"), Tr.t("Off by default, in Settings under BETA. Some head units block "
                + "the link to the car for apps that are not part of the system, and the main screen says NOT "
                + "CONNECTED. This asks Android to lift that block for this app only; the panel's Try Beta button "
                + "opens it. The log says if it failed."));
        item(card, Tr.t("Beta: guess the engine start"), Tr.t("Beta builds only, off by default. For an FYT or Microntek "
                + "CAN box where the head unit gives no engine speed: the engine is taken as running 15 s after "
                + "ignition on. A switch sent before the engine runs is undone by the start."));
        item(card, Tr.t("The file"), Tr.t("Kept in the app's private storage, which other apps and the file manager cannot "
                + "read. Use Share, or Save to Download and then copy that file to a pendrive."));
    }

    private void updates(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Updates"), null);
        item(card, Tr.t("Check for updates now"), Tr.t("In Settings. Needs a network. It turns into Install vX.Y.Z when a newer "
                + "release exists, or says Up to date. Tap Install; Android asks you to confirm."));
        item(card, Tr.t("The first time"), Tr.t("Android says the app is not allowed to install unknown apps. Tap Settings, "
                + "allow it for No Start-Stop, go back and tap Install again."));
        item(card, Tr.t("Check for updates automatically"), Tr.t("About once a day and after a boot, only with a network. It "
                + "shows a notification and never downloads or installs by itself."));
        item(card, Tr.t("Beta program"), Tr.t("In Settings, under UPDATES. Also offers test builds, shown as vX.Y.Z beta N. Leaving does not "
                + "go back: the beta stays until the next stable version."));
        item(card, Tr.t("After an update"), Tr.t("The app closes. Open it again. Settings and the log are kept."));
    }

    private void backgroundStart(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Background start"), Problem.HELP_BACKGROUND);
        para(card, Tr.t("Lets Android start the app without its screen, when the head unit powers on and after it stopped "
                + "the app. Switch off at engine start then also works when another app was on screen."));
        item(card, Tr.t("Turn it on"), Tr.t("Tap Background start in Settings, under AUTOMATIC, or in the first start. Then tap "
                + "Open settings and allow notification access for No Start-Stop. The app reads no notification; Android starts apps that have this access."));
        item(card, Tr.t("What it does then"), Tr.t("A start in the background sends nothing by itself. The app sends its "
                + "switch once the head unit wakes at the next ignition on and the engine runs, if Android kept the app "
                + "running until then."));
        item(card, Tr.t("Check that it works"), Tr.t("After a drive where you did not open the app, the log shows "
                + "\"listener: connected\" and \"watch: service started (by the notification listener)\", then "
                + "\"power state 5\", \"auto: ignition on, waiting for the engine to run\" and \"auto: engine "
                + "running\". Without those lines no switch was sent in the background: open the app before you "
                + "drive."));
        item(card, Tr.t("\"This head unit does not allow a background start.\""), Tr.t("Android 10 and older do not give "
                + "notification access on low-memory units."));
        item(card, Tr.t("Depends on the head unit"), Tr.t("Measured on one Android 10 unit. Some head units stop apps "
                + "themselves and may not let Android start them again. \"This head unit\" below shows its Android version."));
    }

    private void diagnostics(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("Diagnostics line"), null);
        para(card, Tr.t("The line at the top of the Log screen, and under Show log in Settings, shows what happens to "
                + "the log lines while Share diagnostics is on. Lines are stored on the head unit until there is a "
                + "network, then sent to the developer. A failed send also shows at the bottom of the main screen; "
                + "tap it to open Settings."));
        state(card, 0, Tr.t("Diagnostics off"), Tr.t("Nothing is stored for sending and nothing is sent."));
        state(card, ACCENT, Tr.t("Diagnostics on, nothing waiting"), Tr.t("Nothing was sent since the app started."));
        state(card, MUTED, Tr.t("3 lines waiting to send"), Tr.t("They go out in the next batch, a few seconds later."));
        state(card, ACCENT, Tr.t("Sending 3 lines…"), Tr.t("A request is on its way. The dot pulses."));
        state(card, ACCENT, Tr.t("Sending: 500 of 1240 lines"), Tr.t("A backlog goes out in requests of up to 500 lines. "
                + "The bar above the line fills as they go."));
        state(card, ACCENT, Tr.t("Sent 3 lines at 14:32"), Tr.t("The last batch went out. Then: All sent at 14:32."));
        state(card, WARN, Tr.t("Send failed, 1240 lines from 3 days waiting"), Tr.t("No network, or the upload failed. The "
                + "lines stay stored and go out at the next try. Up to 30 days or 5 MB are kept; past that the "
                + "oldest days are dropped."));
    }

    private void troubleshooting(LinearLayout column) {
        LinearLayout card = card(column, Tr.t("If something is wrong"), Problem.HELP_TROUBLE);
        item(card, Tr.t("\"This app may be harmful\" when installing or updating"), Tr.t("Google Play Protect shows this for "
                + "apps it does not know; this one is not on Google Play. Tap Install anyway. If an update stopped "
                + "there, tap Install again. To stop the prompt, turn off Scan apps with Play Protect in the Play Store."));
        item(card, Tr.t("NOT CONNECTED"), Tr.t("The app cannot reach the head unit's car interface. The symbol is dimmed, the "
                + "switch button is grey and nothing is sent. It only works on Topway head units. If the log shows "
                + "TWUtil unavailable, try Beta: reach the car without adb, or with adb run adb shell settings put "
                + "global hidden_api_policy 1."));
        item(card, Tr.t("\"No answer from the car.\""), Tr.t("The switch was sent but not confirmed within 3 seconds. Check the "
                + "instrument cluster before you tap again: it may have worked. With \"Nothing sent.\" after it, "
                + "the car gave no status in time and no switch went out."));
        item(card, Tr.t("Nothing happens at engine start"), Tr.t("Check that Switch off at engine start is on, and that the app "
                + "was running: open it once and leave it on screen when you switch the ignition off, or turn "
                + "Background start on. The log shows \"wake\" and \"auto:\" lines when the app saw the engine start."));
        item(card, Tr.t("Stop-start is on though the screen says OFF"), Tr.t("Tap Car shows the other state, then Switch stop-start "
                + "once."));
    }

    private LinearLayout column() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        return c;
    }

    /** A card with an overline title; key names it for a Help link from the main screen's panel. */
    private LinearLayout card(LinearLayout column, String title, String key) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(24), dp(16), dp(24), dp(20 + Ui.shadowDp()));
        card.setBackgroundDrawable(Ui.card(this));
        TextView t = Ui.overline(this, title.toUpperCase(Locale.ROOT));
        card.addView(t);
        if (key != null) sections.put(key, card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        column.addView(card, lp);
        return card;
    }

    private void para(LinearLayout card, String body) {
        TextView v = Ui.body(this, body, 16, TEXT);
        v.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        card.addView(v, lp);
    }

    private void item(LinearLayout card, String name, String body) {
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(-1, -2);
        nameLp.topMargin = dp(14);
        card.addView(Ui.text(this, name, 16, TEXT, Ui.medium()), nameLp);
        TextView v = Ui.body(this, body, 16, Ui.REASON);
        v.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(2);
        card.addView(v, lp);
    }

    /** One state of the diagnostics line, drawn as on the Log screen; dot 0 is the ring shown while sharing is off. */
    private void state(LinearLayout card, int dot, String line, String body) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View d = new View(this);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        if (dot == 0) shape.setStroke(dp(1.5f), OFF_EDGE);
        else shape.setColor(dot);
        d.setBackgroundDrawable(shape);
        row.addView(d, new LinearLayout.LayoutParams(dp(10), dp(10)));
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(0, -2, 1f);
        lineLp.leftMargin = dp(10);
        row.addView(Ui.text(this, line, 16, TEXT, Ui.medium()), lineLp);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
        rowLp.topMargin = dp(14);
        card.addView(row, rowLp);
        TextView v = Ui.body(this, body, 16, Ui.REASON);
        v.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(2);
        lp.leftMargin = dp(20);
        card.addView(v, lp);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
