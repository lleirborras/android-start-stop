package com.furgo.nostartstop;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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

    /** Older versions kept the log in Android/data, which other apps with storage access can read on Android 9-10. */
    private static void moveOld(Context c, File f) {
        File dir;
        try {
            dir = c.getExternalFilesDir(null);
        } catch (RuntimeException e) {
            return;
        }
        if (dir == null) return;
        moveFile(new File(dir, NAME + ".1"), new File(f.getPath() + ".1"));
        moveFile(new File(dir, NAME), f);
    }

    private static void moveFile(File from, File to) {
        if (!from.exists()) return;
        if (!to.exists() && from.renameTo(to)) return;
        // Across storage volumes a rename fails: append the old lines in front of anything newer, then delete.
        try {
            File tmp = new File(to.getPath() + ".tmp");
            copy(from, tmp, false);
            if (to.exists()) copy(to, tmp, true);
            if (tmp.renameTo(to)) from.delete();
            else tmp.delete();
        } catch (IOException e) {
            Log.w("NoStartStop", "log file: " + e);
        }
    }

    private static void copy(File from, File to, boolean append) throws IOException {
        InputStream in = new FileInputStream(from);
        try {
            OutputStream out = new FileOutputStream(to, append);
            try {
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            } finally {
                out.close();
            }
        } finally {
            in.close();
        }
    }

    /** Appends a timestamped line and returns it as written. */
    static String append(Context c, String line) {
        String stamped = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + line;
        try {
            synchronized (LogFile.class) {
                File f = file(c);
                if (f.length() > MAX_BYTES) f.renameTo(new File(f.getPath() + ".1"));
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
