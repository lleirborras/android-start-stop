package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class ProblemTest {
    private static final int OK = Problem.SENT_OR_NONE, NO_FRAME = Problem.NO_FRAME, REFUSED = Problem.REFUSED;

    public static void main(String[] args) {
        // Nothing wrong: no panel, also while the state is known with the automatic switch off.
        none("nothing", of(false, OK, false, false, false, false, false, false, false, false, true, true));
        none("known state, not followed", of(false, OK, false, false, false, false, false, false, false, false, false,
                false));

        // Everything at once: a tap's failed send comes first, as the feedback line's result does.
        is("send failure over all", of(false, NO_FRAME, true, true, true, true, true, false, true, true, false, false),
                Problem.SEND_FAILED, true, Problem.FIX_SEND);
        is("setup over the rest", of(false, OK, true, true, true, true, true, false, true, true, false, false),
                Problem.SETUP, false, Problem.FIX_SETUP);
        is("unsupported over the link", of(false, OK, false, false, true, true, true, false, true, true, false, false),
                Problem.UNSUPPORTED, false, Problem.FIX_CHANGE_BOX);
        is("link over the automatic switch",
                of(false, OK, false, false, false, true, true, false, true, true, false, false),
                Problem.NO_LINK, true, Problem.FIX_WITHOUT_ADB);
        is("automatic failure over the unknown state",
                of(false, OK, false, false, false, false, false, false, true, true, false, false),
                Problem.AUTO_FAILED, false, Problem.FIX_SEND);
        is("not followed over cannot follow",
                of(false, OK, false, false, false, false, false, false, false, true, false, false),
                Problem.AUTO_OFF, false, Problem.FIX_AUTO_ON);
        is("cannot follow", of(false, OK, false, false, false, false, false, false, false, true, true, false),
                Problem.CANNOT_FOLLOW, false, Problem.FIX_BACKGROUND_START);
        none("unknown and followed", of(false, OK, false, false, false, false, false, false, false, true, true, true));

        // A send in progress hides the send failures, not what blocks a send.
        is("busy hides a send failure", of(true, NO_FRAME, false, false, false, false, false, false, true, true, false,
                true), Problem.AUTO_OFF, false, Problem.FIX_AUTO_ON);
        none("busy hides the automatic failure",
                of(true, OK, false, false, false, false, false, false, true, false, true, true));
        is("busy keeps the setup", of(true, OK, true, false, false, false, false, false, false, false, true, true),
                Problem.SETUP, false, Problem.FIX_SETUP);

        // The texts.
        Problem p = of(false, NO_FRAME, false, false, false, false, false, false, false, false, true, true);
        texts("no frame", p, "Switch not sent", "The car did not answer. Check the cluster before you drive on.",
                null, "Try again", null);
        p = of(false, REFUSED, false, false, false, false, false, false, false, false, true, true);
        texts("refused", p, "Switch not sent",
                "The head unit refused the command. Check the cluster before you drive on.", null, "Try again", null);
        p = of(false, OK, true, false, false, false, false, false, false, false, true, true);
        texts("setup", p, "Confirm your car first", "The app sends nothing until you pick your car's CAN box.", null,
                "Set up your car", Problem.HELP_CAR);
        p = of(false, OK, false, true, true, false, false, false, false, false, true, true);
        texts("not listed", p, "This car is not supported",
                "You picked My car is not listed, so the app sends nothing.", null, "Change CAN box",
                Problem.HELP_CAR);
        p = of(false, OK, false, false, true, false, false, false, false, false, true, true);
        texts("other refusal", p, "This car is not supported",
                "The CAN box you picked does not fit what this head unit reports, so the app sends nothing.", null,
                "Change CAN box", Problem.HELP_CAR);
        p = of(false, OK, false, false, false, true, true, false, false, false, true, true);
        texts("blocked", p, "Cannot reach the car",
                "This head unit blocks the app from the car. Beta mode can reach it without adb.",
                "This head unit did not let the app reach the car.", "Try Beta: reach the car without adb",
                Problem.HELP_TROUBLE);
        // With the beta switch already on, or another failure, the beta switch is no fix.
        p = of(false, OK, false, false, false, true, true, true, false, false, true, true);
        is("blocked with beta on", p, Problem.NO_LINK, true, Problem.FIX_HELP);
        texts("blocked with beta on", p, "Cannot reach the car",
                "This head unit still blocks the app from the car, with Beta: reach the car without adb on.",
                "This head unit did not let the app reach the car.", "Help", Problem.HELP_TROUBLE);
        p = of(false, OK, false, false, false, true, false, false, false, false, true, true);
        is("other link failure", p, Problem.NO_LINK, true, Problem.FIX_HELP);
        texts("other link failure", p, "Cannot reach the car", "The app could not open the head unit's link to the car.",
                "This head unit did not let the app reach the car.", "Help", Problem.HELP_TROUBLE);
        p = of(false, OK, false, false, false, false, false, false, true, false, true, true);
        texts("automatic failure", p, "Automatic switch failed",
                "The app could not turn stop-start off at engine start.", null, "Switch now", Problem.HELP_ENGINE);
        p = of(false, OK, false, false, false, false, false, false, false, true, false, false);
        texts("not followed", p, "Automatic switching is off", "The app will not switch at engine start.", null,
                "Turn on", Problem.HELP_ENGINE);
        p = of(false, OK, false, false, false, false, false, false, false, true, true, false);
        texts("cannot follow", p, "Cannot see the ignition",
                "The app cannot tell when the engine starts, so it cannot switch by itself.", null,
                "Background start", Problem.HELP_BACKGROUND);
        same("spoken", p.spoken(), "Cannot see the ignition. The app cannot tell when the engine starts, so it cannot "
                + "switch by itself.");
        same("spoken with caption",
                of(false, OK, false, false, false, true, false, false, false, false, true, true).spoken(),
                "Cannot reach the car. The app could not open the head unit's link to the car. This head unit did "
                        + "not let the app reach the car.");

        System.out.println("ProblemTest passed");
    }

    private static Problem of(boolean busy, int sendFailure, boolean setupNeeded, boolean notListed,
            boolean carUnsupported, boolean linkDown, boolean twUtilBlocked, boolean withoutAdbOn,
            boolean bootSwitchFailed, boolean unknown, boolean followed, boolean canFollow) {
        return Problem.of(busy, sendFailure, setupNeeded, notListed, carUnsupported, linkDown, twUtilBlocked,
                withoutAdbOn, bootSwitchFailed, unknown, followed, canFollow);
    }

    private static void none(String name, Problem p) {
        if (p != null) throw new AssertionError(name + ": expected no panel but got " + p.title);
    }

    private static void is(String name, Problem p, int kind, boolean red, int fix) {
        if (p == null) throw new AssertionError(name + ": expected a panel but got none");
        if (p.kind != kind) throw new AssertionError(name + ": expected kind " + kind + " but got " + p.kind);
        if (p.red != red) throw new AssertionError(name + ": expected red " + red + " but got " + p.red);
        if (p.fix != fix) throw new AssertionError(name + ": expected fix " + fix + " but got " + p.fix);
    }

    private static void texts(String name, Problem p, String title, String body, String caption, String fix,
            String help) {
        same(name + " title", p.title, title);
        same(name + " body", p.body, body);
        same(name + " caption", p.caption, caption);
        same(name + " fix", p.fixLabel, fix);
        same(name + " help", p.help, help);
    }

    private static void same(String name, String got, String expected) {
        if (expected == null ? got != null : !expected.equals(got)) {
            throw new AssertionError(name + ": expected '" + expected + "' but got '" + got + "'");
        }
    }
}
