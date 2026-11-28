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
        check("frame is car data", LogLine.carData("2026-11-28 15:31:38  frame 80 00 01 00"), true);
        check("unit id is car data", LogLine.carData("2026-11-28 15:31:38  unit id Ts18.1.1-100-961-A7419D-260127-TS"), true);
        check("engine is car data", LogLine.carData("2026-11-28 15:31:38  engine rpm=800 speed=0"), true);
        check("status is not", LogLine.carData("2026-11-28 15:31:38  status 00 4A 6B F0 99 10 C3 1E 80"), false);
        check("auto line is not", LogLine.carData("2026-11-28 15:31:38  auto: frame went out"), false);
        check("battery is car data", LogLine.carData("2026-11-28 15:31:38  battery 14.26 V"), true);
        check("watch battery is not", LogLine.carData("2026-11-28 15:31:38  watch: battery 14.26 V"), false);
        System.out.println("LogLineTest passed");
    }

    private static void check(String name, Object got, Object want) {
        if (!got.equals(want)) {
            System.err.println("FAIL " + name + ": got " + got + ", want " + want);
            System.exit(1);
        }
    }
}
