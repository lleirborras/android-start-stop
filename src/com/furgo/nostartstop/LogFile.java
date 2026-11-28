package com.furgo.nostartstop;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/** The app log, in private storage; the Log screen shares it or saves a copy to Download. */
final class LogFile {
    private static final String NAME = "nostartstop.log";
    private static final long MAX_BYTES = 512 * 1024;

    private static boolean moved;

    /** In the app's private storage: with Record car data on it may hold vehicle details. */
    static File file(Context c) {
        File f = new File(c.getFilesDir(), NAME);
        synchronized (LogFile.class) {
            if (!moved) {
                moved = true;
                moveOld(c, f);
            }
        }
        return f;
    }

    /**
     * Older versions kept the log in Android/data, which other apps with storage access can read on Android 9-10,
     * and write on Android 9 and older: its content is taken as untrusted, at most MAX_BYTES of whole lines, the
     * newest kept. The old files are deleted whatever happens, also when the private log already exists.
     */
    private static void moveOld(Context c, File f) {
        File dir;
        try {
            dir = c.getExternalFilesDir(null);
        } catch (RuntimeException e) {
            return;
        }
        if (dir == null) return;
        File old = new File(dir, NAME), older = new File(dir, NAME + ".1");
        try {
            if (f.exists() || (!old.exists() && !older.exists())) return;
            byte[] newer = tailOf(old, MAX_BYTES);
            byte[] before = tailOf(older, MAX_BYTES - newer.length);
            File tmp = new File(f.getPath() + ".tmp");
            OutputStream out = new FileOutputStream(tmp);
            try {
                out.write(before);
                out.write(newer);
            } finally {
                out.close();
            }
            if (!tmp.renameTo(f)) tmp.delete();
            rotate(f);
        } catch (IOException | RuntimeException e) {
            Log.w("NoStartStop", "log file: " + e);
        } finally {
            old.delete();
            older.delete();
        }
    }

    /** At most max bytes from the end of the file, whole lines only; empty when it is missing. */
    private static byte[] tailOf(File f, long max) throws IOException {
        if (!f.exists() || max <= 0) return new byte[0];
        RandomAccessFile r = new RandomAccessFile(f, "r");
        try {
            long length = r.length();
            int n = (int) Math.min(length, max);
            byte[] b = new byte[n];
            r.seek(length - n);
            r.readFully(b);
            return LogMigration.wholeLines(b, n < length);
        } finally {
            r.close();
        }
    }

    private static void rotate(File f) {
        if (f.length() > MAX_BYTES) f.renameTo(new File(f.getPath() + ".1"));
    }

    /** Appends a timestamped line and returns it as written. */
    static String append(Context c, String line) {
        String stamped = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + line;
        try {
            synchronized (LogFile.class) {
                File f = file(c);
                rotate(f);
                FileWriter w = new FileWriter(f, true);
                try {
                    w.write(stamped + "\n");
                } finally {
                    w.close();
                }
            }
        } catch (IOException e) {
            Log.w("NoStartStop", "log file: " + e);
        }
        Telemetry.log(c, line);
        return stamped;
    }

    static ArrayDeque<String> tail(Context c, int max) {
        ArrayDeque<String> lines = new ArrayDeque<String>();
        try {
            BufferedReader r = new BufferedReader(new FileReader(file(c)));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    lines.addLast(line);
                    if (lines.size() > max) lines.removeFirst();
                }
            } finally {
                r.close();
            }
        } catch (IOException e) {
            // No log yet.
        }
        return lines;
    }
}
