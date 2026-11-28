package com.furgo.nostartstop;

import java.util.Arrays;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class FirstRunTest {
    private static final int WELCOME = FirstRun.WELCOME, CAR = FirstRun.CAR, AUTOMATIC = FirstRun.AUTOMATIC,
            DIAGNOSTICS = FirstRun.DIAGNOSTICS, DONE = FirstRun.DONE;

    public static void main(String[] args) {
        // Any sign of earlier use skips it, also a car the setup asks about again; a new install sees it, until Done.
        flag("used before", FirstRun.initiallyDone(true), true);
        flag("fresh install", FirstRun.initiallyDone(false), false);

        // The automatic step shows what is stored; only a fresh install starts with it on.
        flag("automatic never set", FirstRun.automaticShown(null), true);
        flag("automatic stored off", FirstRun.automaticShown(Boolean.FALSE), false);
        flag("automatic stored on", FirstRun.automaticShown(Boolean.TRUE), true);

        steps("with diagnostics to ask", FirstRun.steps(true, false), WELCOME, CAR, AUTOMATIC, DIAGNOSTICS, DONE);
        steps("diagnostics answered", FirstRun.steps(true, true), WELCOME, CAR, AUTOMATIC, DONE);
        steps("no PostHog key", FirstRun.steps(false, false), WELCOME, CAR, AUTOMATIC, DONE);

        flag("car not confirmed", FirstRun.canNext(CAR, false, false), false);
        flag("car confirmed", FirstRun.canNext(CAR, true, false), true);
        flag("diagnostics unanswered", FirstRun.canNext(DIAGNOSTICS, true, false), false);
        flag("diagnostics answered", FirstRun.canNext(DIAGNOSTICS, true, true), true);
        flag("welcome", FirstRun.canNext(WELCOME, false, false), true);
        flag("automatic", FirstRun.canNext(AUTOMATIC, false, false), true);

        flag("skip welcome", FirstRun.canSkip(WELCOME), true);
        flag("no skip past the car", FirstRun.canSkip(CAR), false);
        flag("skip automatic", FirstRun.canSkip(AUTOMATIC), true);
        flag("no skip past diagnostics", FirstRun.canSkip(DIAGNOSTICS), false);
        flag("no skip on done", FirstRun.canSkip(DONE), false);

        // The old question stays only as a fallback, after the flow, for a build that can share.
        flag("ask after the flow", FirstRun.askDiagnostics(true, true, false), true);
        flag("not during the flow", FirstRun.askDiagnostics(false, true, false), false);
        flag("not when answered", FirstRun.askDiagnostics(true, true, true), false);
        flag("not without a key", FirstRun.askDiagnostics(true, false, false), false);

        same("done, automatic", FirstRun.doneText(true),
                "All set. The app will switch stop-start off at the next engine start.");
        same("done, by hand", FirstRun.doneText(false),
                "All set. Tap Switch stop-start, or hold the symbol, to switch it.");

        System.out.println("FirstRunTest passed");
    }

    private static void steps(String name, int[] got, int... expected) {
        if (!Arrays.equals(got, expected)) {
            throw new AssertionError(name + ": expected " + Arrays.toString(expected) + " but got "
                    + Arrays.toString(got));
        }
    }

    private static void flag(String name, boolean got, boolean expected) {
        if (got != expected) throw new AssertionError(name + ": expected " + expected + " but got " + got);
    }

    private static void same(String name, String got, String expected) {
        if (!expected.equals(got)) throw new AssertionError(name + ": expected '" + expected + "' but got '" + got + "'");
    }
}
