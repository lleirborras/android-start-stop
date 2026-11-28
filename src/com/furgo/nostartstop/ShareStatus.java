package com.furgo.nostartstop;

/** The diagnostics line on the Log screen and under Show log in Settings: what diagnostics sharing is doing now. */
final class ShareStatus {
    /** How long "Sent N lines" shows before it turns into "All sent". */
    static final long SENT_MS = 8000;

    /** The dot: RING is the empty ring of sharing off. */
    static final int RING = 0, OK = 1, WAITING = 2, FAILED = 3;

    final String text;
    /** The text in the bright colour instead of the muted one. */
    final boolean bright;
    final int dot;
    final boolean pulse;
    /** The part of the rule above the line that is filled, 0 to 1. */
    final float fill;
    /** Milliseconds after which the line changes by itself, or -1. */
    final long recheckMs;

    private ShareStatus(String text, boolean bright, int dot, boolean pulse, float fill, long recheckMs) {
        this.text = text;
        this.bright = bright;
        this.dot = dot;
        this.pulse = pulse;
        this.fill = fill;
        this.recheckMs = recheckMs;
    }

    /**
     * on is the Share diagnostics switch; the rest are the values of the same names in {@link Telemetry}, with waiting
     * below 0 before the lines were counted. now and lastSentAt are wall-clock milliseconds.
     */
    static ShareStatus of(boolean on, boolean sending, int sendDone, int sendTotal, boolean failed, int waiting,
            int waitingDays, int lastSent, long lastSentAt, long now) {
        int n = waiting;
        long sentAt = lastSentAt;
        String s;
        boolean bright = false;
        int dot = OK;
        boolean pulse = false;
        float fill = 0;
        long recheckMs = -1;
        if (!on) {
            s = Tr.t("Diagnostics off");
            dot = RING;
        } else if (sending) {
            int done = sendDone, total = sendTotal;
            s = done > 0 && total > done ? Tr.t("Sending: {0} of {1}", done, lines(total))
                    : n > 0 ? Tr.t("Sending {0}…", lines(n)) : Tr.t("Sending…");
            fill = total > 0 ? Math.min(1f, (float) done / total) : 0;
            bright = true;
            pulse = true;
        } else if (failed && n > 0) {
            s = Tr.t("Send failed, {0} waiting", stored(n, waitingDays));
            dot = FAILED;
        } else if (n > 0) {
            s = Tr.t("{0} waiting to send", stored(n, waitingDays));
            dot = WAITING;
        } else if (sentAt > 0) {
            long age = now - sentAt;
            if (age >= 0 && age < SENT_MS) {
                s = Tr.t("Sent {0} at {1}", lines(lastSent), Feedback.clock(sentAt));
                bright = true;
                recheckMs = SENT_MS - age;
            } else {
                s = Tr.t("All sent at {0}", Feedback.clock(sentAt));
            }
        } else {
            s = n < 0 ? Tr.t("Diagnostics on") : Tr.t("Diagnostics on, nothing waiting");
        }
        return new ShareStatus(s, bright, dot, pulse, fill, recheckMs);
    }

    /** For example "1240 lines from 3 days". */
    private static String stored(int n, int days) {
        return days > 1 ? Tr.t("{0} from {1} days", lines(n), days) : lines(n);
    }

    private static String lines(int n) {
        return n == 1 ? Tr.t("1 line") : Tr.t("{0} lines", n);
    }
}
