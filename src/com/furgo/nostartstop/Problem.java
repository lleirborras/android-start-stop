package com.furgo.nostartstop;

/**
 * The wrong-state panel of the main screen: the one problem that keeps stop-start from being switched off, and its one
 * fix. Its order follows the feedback line's ({@link Feedback#of}): a tap's failed send, then the car setup, the
 * unsupported car, the missing link and the failed automatic switch; then why an unknown state is not followed.
 */
final class Problem {
    static final int SEND_FAILED = 1, SETUP = 2, UNSUPPORTED = 3, NO_LINK = 4, AUTO_FAILED = 5, AUTO_OFF = 6,
            CANNOT_FOLLOW = 7;
    /** What the fix button does. */
    static final int FIX_SEND = 1, FIX_SETUP = 2, FIX_CHANGE_BOX = 3, FIX_WITHOUT_ADB = 4, FIX_AUTO_ON = 5,
            FIX_BACKGROUND_START = 6, FIX_HELP = 7;
    /** How a tap's switch ended when nothing went out to the car. */
    static final int SENT_OR_NONE = 0, NO_FRAME = 1, REFUSED = 2;
    /** The Help sections the panel links to. */
    static final String HELP_CAR = "car", HELP_ENGINE = "engine_start", HELP_BACKGROUND = "background_start",
            HELP_TROUBLE = "trouble";

    final int kind;
    /** Red for a link or send that failed, amber otherwise. */
    final boolean red;
    final String title, body;
    /** A muted line under the body, or null. */
    final String caption;
    final String fixLabel;
    final int fix;
    /** The Help section of the "Help" link, or null for none; FIX_HELP opens it from the fix button instead. */
    final String help;

    private Problem(int kind, boolean red, String title, String body, String caption, String fixLabel, int fix,
            String help) {
        this.kind = kind;
        this.red = red;
        this.title = title;
        this.body = body;
        this.caption = caption;
        this.fixLabel = fixLabel;
        this.fix = fix;
        this.help = help;
    }

    /**
     * Null when nothing is wrong. busy: a tap or the automatic switch is being sent, which hides the send failures.
     * sendFailure: SENT_OR_NONE, NO_FRAME or REFUSED for the last tap. notListed: the user confirmed "My car is not
     * listed". twUtilBlocked: the link failed because Android hides the vendor class. unknown: the shown state is
     * UNKNOWN. followed and canFollow are the inputs of {@link Feedback#hint}.
     */
    static Problem of(boolean busy, int sendFailure, boolean setupNeeded, boolean notListed, boolean carUnsupported,
            boolean linkDown, boolean twUtilBlocked, boolean withoutAdbOn, boolean bootSwitchFailed, boolean unknown,
            boolean followed, boolean canFollow) {
        if (!busy && sendFailure != SENT_OR_NONE) {
            return new Problem(SEND_FAILED, true, Tr.t("Switch not sent"), sendFailure == REFUSED
                    ? Tr.t("The head unit refused the command. Check the cluster before you drive on.")
                    : Tr.t("The car did not answer. Check the cluster before you drive on."), null, Tr.t("Try again"), FIX_SEND,
                    null);
        }
        if (setupNeeded) {
            return new Problem(SETUP, false, Tr.t("Confirm your car first"),
                    Tr.t("The app sends nothing until you pick your car's CAN box."), null, Tr.t("Set up your car"), FIX_SETUP,
                    HELP_CAR);
        }
        if (carUnsupported) {
            return new Problem(UNSUPPORTED, false, Tr.t("This car is not supported"), notListed
                    ? Tr.t("You picked \u201cMy car is not listed\u201d, so the app sends nothing.")
                    : Tr.t("The CAN box you picked does not fit what this head unit reports, so the app sends nothing."),
                    null, Tr.t("Change CAN box"), FIX_CHANGE_BOX, HELP_CAR);
        }
        if (linkDown) {
            if (twUtilBlocked && !withoutAdbOn) {
                return new Problem(NO_LINK, true, Tr.t("Cannot reach the car"),
                        Tr.t("This head unit blocks the app from the car. Beta mode can reach it without adb."),
                        null, Tr.t("Try Beta: reach the car without adb"), FIX_WITHOUT_ADB, HELP_TROUBLE);
            }
            return new Problem(NO_LINK, true, Tr.t("Cannot reach the car"), twUtilBlocked
                    ? Tr.t("This head unit still blocks the app from the car, with Beta: reach the car without adb on.")
                    : Tr.t("The app could not open the head unit's link to the car."), null, Tr.t("Help"),
                    FIX_HELP, HELP_TROUBLE);
        }
        if (!busy && bootSwitchFailed) {
            return new Problem(AUTO_FAILED, false, Tr.t("Automatic switch failed"),
                    Tr.t("The app could not turn stop-start off at engine start."), null, Tr.t("Switch now"), FIX_SEND,
                    HELP_ENGINE);
        }
        if (unknown && !followed) {
            return new Problem(AUTO_OFF, false, Tr.t("Automatic switching is off"),
                    Tr.t("The app will not switch at engine start."), null, Tr.t("Turn on"), FIX_AUTO_ON, HELP_ENGINE);
        }
        if (unknown && !canFollow) {
            return new Problem(CANNOT_FOLLOW, false, Tr.t("Cannot see the ignition"),
                    Tr.t("The app cannot tell when the engine starts, so it cannot switch by itself."), null,
                    Tr.t("Background start"), FIX_BACKGROUND_START, HELP_BACKGROUND);
        }
        return null;
    }

    /** Read out as one: the title, the body and the caption. The buttons are read on their own. */
    String spoken() {
        return title + ". " + body + (caption != null ? " " + caption : "");
    }
}
