package com.furgo.nostartstop;

/**
 * The guided first start: what it does, the car, the automatic switch, diagnostics, done. Whether it is done is
 * stored once: an install that already confirmed its car counts as done and never sees it.
 */
final class FirstRun {
    static final int WELCOME = 0, CAR = 1, AUTOMATIC = 2, DIAGNOSTICS = 3, DONE = 4;

    private FirstRun() {
    }

    /**
     * The flag stored when none is stored yet, on the first start of a build that has the flow. usedBefore: any sign
     * of an earlier version, such as a CAN box once picked or the diagnostics question answered, whatever the car
     * setup decides now.
     */
    static boolean initiallyDone(boolean usedBefore) {
        return usedBefore;
    }

    /** The automatic step's switch: what is stored, or on for a fresh install. */
    static boolean automaticShown(Boolean stored) {
        return stored == null || stored;
    }

    /** The steps in order. Diagnostics only in builds that can share them, and only while unanswered. */
    static int[] steps(boolean diagnosticsConfigured, boolean diagnosticsAnswered) {
        return diagnosticsConfigured && !diagnosticsAnswered
                ? new int[]{WELCOME, CAR, AUTOMATIC, DIAGNOSTICS, DONE}
                : new int[]{WELCOME, CAR, AUTOMATIC, DONE};
    }

    /** Next is off on the car step until a CAN box is confirmed, and on diagnostics until it is answered. */
    static boolean canNext(int step, boolean carConfirmed, boolean diagnosticsAnswered) {
        if (step == CAR) return carConfirmed;
        if (step == DIAGNOSTICS) return diagnosticsAnswered;
        return true;
    }

    /** Skip only where nothing is left unsafe or unanswered: past the welcome, and past the automatic switch. */
    static boolean canSkip(int step) {
        return step == WELCOME || step == AUTOMATIC;
    }

    /** The old diagnostics question, only for an answer the flow did not get. */
    static boolean askDiagnostics(boolean done, boolean configured, boolean answered) {
        return done && configured && !answered;
    }

    static String doneText(boolean automatic) {
        return automatic ? Tr.t("All set. The app will switch stop-start off at the next engine start.")
                : Tr.t("All set. Tap Switch stop-start, or hold the symbol, to switch it.");
    }
}
