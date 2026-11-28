package com.furgo.nostartstop;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** The feedback line of the stop-start card: the first of its sources that has something to say. */
final class Feedback {
    /** KEEP: the line keeps the colour it had. RESULT: the colour of the last result. */
    static final int KEEP = 0, MUTED = 1, WARN = 2, RESULT = 3;

    final String text;
    final int color;
    /** The line only gives the time of the last switch, which the main screen may show beside the state tag. */
    final boolean idle;
    /** The line says why the app cannot reach the car, which the main screen shows before the hint. */
    final boolean linkReason;

    private Feedback(String text, int color) {
        this(text, color, false, false);
    }

    private Feedback(String text, int color, boolean idle, boolean linkReason) {
        this.text = text;
        this.color = color;
        this.idle = idle;
        this.linkReason = linkReason;
    }

    /**
     * note is null when there is none; result is empty when there is none; lastSwitchAt is the wall-clock time of the
     * last switch of this ignition cycle, or 0.
     */
    static Feedback of(String note, boolean autoSwitching, String result, boolean pending, boolean linkDown,
            boolean bootSwitchFailed, long lastSwitchAt, boolean lastSwitchAtBoot) {
        return of(note, autoSwitching, result, pending, linkDown, false, bootSwitchFailed, lastSwitchAt,
                lastSwitchAtBoot);
    }

    /** carUnsupported: the link works but the head unit is set up for a car or CAN box the app does not support. */
    static Feedback of(String note, boolean autoSwitching, String result, boolean pending, boolean linkDown,
            boolean carUnsupported, boolean bootSwitchFailed, long lastSwitchAt, boolean lastSwitchAtBoot) {
        return of(note, autoSwitching, result, pending, linkDown, false, carUnsupported, bootSwitchFailed,
                lastSwitchAt, lastSwitchAtBoot);
    }

    /** setupNeeded: the user has not confirmed the car yet, see {@link CarSetup}. */
    static Feedback of(String note, boolean autoSwitching, String result, boolean pending, boolean linkDown,
            boolean setupNeeded, boolean carUnsupported, boolean bootSwitchFailed, long lastSwitchAt,
            boolean lastSwitchAtBoot) {
        if (note != null) {
            return new Feedback(note, WARN);
        } else if (autoSwitching) {
            return new Feedback(Tr.t("Switching…"), MUTED);
        } else if (result.isEmpty() && pending) {
            return new Feedback("", KEEP);
        } else if (result.isEmpty() && setupNeeded) {
            return new Feedback(Tr.t("Confirm your car before the app sends anything."), MUTED);
        } else if (result.isEmpty() && carUnsupported) {
            return new Feedback(Tr.t("This car or CAN box is not supported. Nothing sent."), MUTED);
        } else if (result.isEmpty() && linkDown) {
            return new Feedback(Tr.t("This head unit did not let the app reach the car."), MUTED, false, true);
        } else if (result.isEmpty() && bootSwitchFailed) {
            return new Feedback(Tr.t("Automatic switch failed. Tap to switch."), WARN);
        } else if (result.isEmpty() && lastSwitchAt != 0) {
            return new Feedback(lastSwitchAtBoot ? Tr.t("{0} (automatic)", sent(lastSwitchAt)) : sent(lastSwitchAt), MUTED, true,
                    false);
        } else {
            return new Feedback(result, RESULT);
        }
    }

    /** For example "Sent at 14:50": the line after a tap's switch, and the start of the idle line. */
    static String sent(long wallMs) {
        return Tr.t("Sent at {0}", clock(wallMs));
    }

    /**
     * The one hint line under the state word. fromCar: the state was read from the car; sent: it is implied by a
     * switch sent while the model was unknown; canSwitch: a tap would send now; followed: Switch off at engine start
     * is on; canFollow: the app follows the ignition right now.
     */
    static String hint(int state, boolean fromCar, boolean sent, boolean canSwitch, boolean followed,
            boolean canFollow) {
        boolean on = state == AssumedState.ON;
        if (fromCar) return on && canSwitch ? Tr.t("Read from the car. Tap Switch to turn it off.") : Tr.t("Read from the car.");
        if (sent) return followed ? Tr.t("From the switch sent. Check the cluster.") : Tr.t("Not followed while Switch off at engine start is off.");
        if (on && canSwitch) return Tr.t("Assumed. Tap Switch to turn it off.");
        if (state != AssumedState.UNKNOWN) return Tr.t("Assumed. Check the instrument cluster.");
        if (!followed) return Tr.t("Not followed while Switch off at engine start is off.");
        if (!canFollow) return Tr.t("Cannot follow the ignition. Check the cluster.");
        return Tr.t("Unknown since ignition off. Check the cluster, then tap Started or Stopped.");
    }

    /** Wall-clock milliseconds as "HH:mm" in the device's time zone. */
    static String clock(long wallMs) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(wallMs));
    }
}
