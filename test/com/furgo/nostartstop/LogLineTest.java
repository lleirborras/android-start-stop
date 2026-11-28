package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class LogLineTest {
    public static void main(String[] args) {
        check("date stripped", LogLine.text("2026-11-28 12:00:01 sent"), "12:00:01 sent");
        check("short line kept", LogLine.text("short"), "short");
        check("line of exactly the date width kept", LogLine.text("2026-11-28 "), "2026-11-28 ");
        check("fail is a warning", LogLine.warn("12:00 Send FAILED"), true);
        check("unavailable is a warning", LogLine.warn("12:00 Box Unavailable"), true);
        check("error is a warning", LogLine.warn("12:00 error 5"), true);
        check("plain line is not a warning", LogLine.warn("12:00 sent"), false);
        System.out.println("LogLineTest passed");
    }

    private static void check(String name, Object got, Object want) {
        if (!got.equals(want)) {
            System.err.println("FAIL " + name + ": got " + got + ", want " + want);
            System.exit(1);
        }
    }
}
