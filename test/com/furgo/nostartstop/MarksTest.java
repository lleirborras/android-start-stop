package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class MarksTest {
    public static void main(String[] args) {
        Marks m = new Marks();
        check("start", m.tap(0, 1000, "ignored"), "mark start: door open");
        check("open", m.open(), 0);
        check("another action waits", m.tap(1, 2000, null), null);
        check("done with seconds", m.tap(0, 5400, null), "mark done: door open, 4 s");
        check("closed", m.open(), -1);

        check("other with note", m.tap(Marks.OTHER, 0, " wipers\non,  fast! "), "mark start: other (wipers on, fast)");
        check("other done keeps note", m.tap(Marks.OTHER, 2000, "changed"), "mark done: other (wipers on, fast), 2 s");
        check("other without note", m.tap(Marks.OTHER, 0, "  "), "mark start: other");
        m.tap(Marks.OTHER, 0, null);

        check("no expiry before timeout", m.expire(10), null);
        m.tap(5, 0, null);
        check("not yet", m.expire(Marks.TIMEOUT_MS - 1), null);
        check("expires", m.expire(Marks.TIMEOUT_MS), "mark not done: engine stop, 60 s");
        check("free after expiry", m.open(), -1);

        check("late expiry keeps the real age", tapThen(m, 4, 0).expire(95_000), "mark not done: engine start, 95 s");
        check("close with nothing open", m.close(5), null);
        m.tap(Marks.OTHER, 1000, "horn");
        check("close", m.close(4000), "mark not done: other (horn), 3 s, screen closed");
        Marks r = new Marks();
        r.restore(Marks.OTHER, 500, "horn\n");
        check("restored", r.tap(Marks.OTHER, 2500, null), "mark done: other (horn), 2 s");
        r.restore(42, 0, null);
        check("restore of a bad index ignored", r.open(), -1);
        check("bad index", m.tap(99, 0, null), null);
        check("note capped", Marks.note("abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxyz").length(), Marks.MAX_NOTE);
        check("note null", Marks.note(null), "");
        check("note strips symbols", Marks.note("a\u0000b<c>|d"), "abcd");
        check("mark is not car data", LogLine.carData("2026-11-28 15:31:38  mark start: door open"), false);
        System.out.println("MarksTest passed");
    }

    private static Marks tapThen(Marks m, int action, long now) {
        m.tap(action, now, null);
        return m;
    }

    private static void check(String name, Object got, Object want) {
        if (got == null ? want != null : !got.equals(want)) {
            System.err.println("FAIL " + name + ": got " + got + ", want " + want);
            System.exit(1);
        }
    }
}
