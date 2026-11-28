package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class ListenerLogTest {
    private static final String C = ListenerLog.CONNECTED, D = ListenerLog.DISCONNECTED;

    public static void main(String[] args) {
        check("first line ever", ListenerLog.changed(null, null, C, "b1"), true);
        check("same state, same boot", ListenerLog.changed(C, "b1", C, "b1"), false);
        check("state changed", ListenerLog.changed(C, "b1", D, "b1"), true);
        check("disconnected again", ListenerLog.changed(D, "b1", D, "b1"), false);
        check("new boot logs the same state", ListenerLog.changed(C, "b1", C, "b2"), true);
        System.out.println("ListenerLogTest passed");
    }

    private static void check(String name, boolean got, boolean want) {
        if (got != want) throw new AssertionError(name + ": expected " + want + " but got " + got);
    }
}
