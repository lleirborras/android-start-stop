package com.furgo.nostartstop;

import java.nio.charset.StandardCharsets;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class LogMigrationTest {
    public static void main(String[] args) {
        check("whole file kept", "a\nb\n", false, "a\nb\n");
        check("missing newline added", "a\nb", false, "a\nb\n");
        check("cut drops the partial first line", "rtial\nb\nc\n", true, "b\nc\n");
        check("cut and no newline at the end", "rtial\nb", true, "b\n");
        check("cut inside the only line", "no newline at all", true, "");
        check("empty", "", false, "");
        check("cut right after a newline drops nothing more", "\nb\n", true, "b\n");
        System.out.println("LogMigrationTest passed");
    }

    private static void check(String name, String tail, boolean cut, String want) {
        String got = new String(LogMigration.wholeLines(tail.getBytes(StandardCharsets.UTF_8), cut),
                StandardCharsets.UTF_8);
        if (!got.equals(want)) throw new AssertionError(name + ": expected '" + want + "' but got '" + got + "'");
    }
}
