package com.furgo.nostartstop;

/** The pure part of moving an old log file: whole lines only, each ending with a newline, within a byte budget. */
final class LogMigration {
    private LogMigration() {
    }

    /**
     * tail is the end of a file; cut says the file was longer, so its first, partial line is dropped. The result
     * ends with '\n' unless it is empty, so the next part cannot run on into its last line.
     */
    static byte[] wholeLines(byte[] tail, boolean cut) {
        int start = 0;
        if (cut) {
            while (start < tail.length && tail[start] != '\n') start++;
            start = Math.min(tail.length, start + 1);
        }
        int n = tail.length - start;
        if (n == 0) return new byte[0];
        boolean ends = tail[tail.length - 1] == '\n';
        byte[] out = new byte[ends ? n : n + 1];
        System.arraycopy(tail, start, out, 0, n);
        if (!ends) out[n] = '\n';
        return out;
    }
}
