package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class CarWarningsTest {
    public static void main(String[] args) {
        check("driver door", CarWarnings.describe(58, bytes(0x01, 0x58)), " (car warnings: left front door open)");
        check("none", CarWarnings.describe(58, bytes(0x00)), " (car warnings: none)");
        check("two", CarWarnings.describe(58, bytes(0x02, 0x53, 0x3c)),
                " (car warnings: boot open, front seat belt not fastened)");
        check("unnamed code", CarWarnings.describe(58, bytes(0x01, 0x2b)), " (car warnings: code 2B)");
        check("code past the list", CarWarnings.describe(58, bytes(0x01, 0xF0)), " (car warnings: code F0)");
        check("count longer than the frame", CarWarnings.describe(58, bytes(0x03, 0x58)), "");
        check("empty", CarWarnings.describe(58, new byte[0]), "");
        check("other frame", CarWarnings.describe(49, bytes(0x01, 0x58)), "");
        System.out.println("CarWarningsTest passed");
    }

    private static byte[] bytes(int... v) {
        byte[] b = new byte[v.length];
        for (int i = 0; i < v.length; i++) b[i] = (byte) v[i];
        return b;
    }

    private static void check(String name, Object got, Object want) {
        if (!got.equals(want)) {
            System.err.println("FAIL " + name + ": got " + got + ", want " + want);
            System.exit(1);
        }
    }
}
