package com.furgo.nostartstop;

import java.util.Locale;

/** One line of the log file as the Log screen shows it. */
final class LogLine {
    private static final int DATE = 11;   // "yyyy-MM-dd " in front of each line

    private LogLine() {
    }

    /** The line without its date; a line no longer than the date is kept whole. */
    static String text(String line) {
        return line.length() > DATE ? line.substring(DATE) : line;
    }

    /** True for a line that reports a failure, drawn in the warning colour. */
    static boolean warn(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.contains("fail") || lower.contains("unavailable") || lower.contains("error");
    }

    /**
     * Whether a log line is raw car data, written only with Record car data on: frames, the unit identity, engine and
     * battery readings. The status and function lines are always logged and hold only the stop-start settings.
     */
    static boolean carData(String line) {
        String t = text(line);
        return t.matches("[0-9:]{8} {2}(frame |unit id |unit config |engine rpm=|battery ).*");
    }
}
