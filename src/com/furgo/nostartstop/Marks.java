package com.furgo.nostartstop;

/**
 * Marks in the log for what the driver does while car data is recorded, so the frames can be matched to actions.
 * Each action is bracketed: a tap just before it logs "mark start", a tap on Done just after it logs "mark done".
 * The log keeps English names whatever the language.
 */
final class Marks {
    static final String[] ACTIONS = {"door open", "door close", "reverse in", "reverse out", "engine start",
            "engine stop", "auto stop", "auto restart", "other"};
    /** The buttons' English text, looked up in {@link Strings}; one per action. */
    static final String[] LABELS = {"Open a door", "Close the door", "Engage reverse", "Leave reverse",
            "Start the engine", "Stop the engine", "Engine stops by itself", "Engine restarts by itself",
            "Something else"};
    static final int OTHER = ACTIONS.length - 1;
    /** An action not marked done by then ends without a done time: a key turned off stops the app before Done. */
    static final long TIMEOUT_MS = 60_000;
    static final int MAX_NOTE = 40;

    private int open = -1;
    private long startedAt;
    private String note = "";

    /** The action started and not done yet, or -1. */
    int open() {
        return open;
    }

    long startedAt() {
        return startedAt;
    }

    /**
     * A tap on action i: starts it, or marks it done when it is the open one. Returns the log line, or null when
     * another action is still open. The note names the "other" action and is ignored for the rest.
     */
    String tap(int i, long now, String rawNote) {
        if (i < 0 || i >= ACTIONS.length) return null;
        if (open == i) {
            String line = "mark done: " + name(i, note) + ", " + Math.max(0, (now - startedAt) / 1000) + " s";
            open = -1;
            return line;
        }
        if (open >= 0) return null;
        open = i;
        startedAt = now;
        note = i == OTHER ? note(rawNote) : "";
        return "mark start: " + name(i, note);
    }

    /** Ends an open action not marked done after TIMEOUT_MS; returns its log line, or null. */
    String expire(long now) {
        if (open < 0 || now - startedAt < TIMEOUT_MS) return null;
        return end(now, "");
    }

    /** Ends the open action when the screen closes; returns its log line, or null when none is open. */
    String close(long now) {
        return open < 0 ? null : end(now, ", screen closed");
    }

    /** Takes over an open action from before the screen was rebuilt. */
    void restore(int action, long started, String savedNote) {
        if (action < 0 || action >= ACTIONS.length) return;
        open = action;
        startedAt = started;
        note = action == OTHER ? note(savedNote) : "";
    }

    String note() {
        return note;
    }

    private String end(long now, String why) {
        String line = "mark not done: " + name(open, note) + ", " + Math.max(0, (now - startedAt) / 1000) + " s" + why;
        open = -1;
        return line;
    }

    private static String name(int i, String note) {
        return note.isEmpty() ? ACTIONS[i] : ACTIONS[i] + " (" + note + ")";
    }

    /** The note as it goes into a log that may be shared: letters, digits, spaces and . , - only, one line, short. */
    static String note(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int k = 0; k < s.length() && b.length() < MAX_NOTE; k++) {
            char c = s.charAt(k);
            if (Character.isLetterOrDigit(c) || c == '.' || c == ',' || c == '-') b.append(c);
            else if (Character.isWhitespace(c) && b.length() > 0 && b.charAt(b.length() - 1) != ' ') b.append(' ');
        }
        return b.toString().trim();
    }
}
