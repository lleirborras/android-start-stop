package com.furgo.nostartstop;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Diagnostics the user agreed to on first launch: sends the app's log lines to PostHog. Lines are kept in one file per
 * day (see TelemetryStore) so they survive the head unit being offline, and go out the next time a line is logged with a
 * connection. Uploads are batched: at most one every few seconds, so a burst of log lines does not cost a request each.
 * Failures are only logged to logcat: logging them through LogFile would feed them back in here.
 */
final class Telemetry {
    private static final String TAG = "NoStartStop";
    private static final String DIR = "telemetry";
    private static final String OLD_QUEUE = "telemetry-queue";
    private static final long SEND_DELAY_S = 3;
    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor();
    // Worker thread only.
    private static boolean sendScheduled;
    private static TelemetryStore store;
    private static long backoffMs;
    private static long retryAt;   // elapsedRealtime

    // What the screen shows about sending. Written on the worker thread, read on the main thread.
    /** Lines stored and not sent yet, or -1 before they were counted. */
    static volatile int waiting = -1;
    /** Days those lines are from. */
    static volatile int waitingDays;
    /** A request is on its way. */
    static volatile boolean sending;
    /** While sending: the lines that were waiting when this send began, and how many of them went so far. */
    static volatile int sendTotal, sendDone;
    /** The last send failed. */
    static volatile boolean failed;
    /** Lines of the last send that sent some, and its wall clock time; 0 before the first one in this process. */
    static volatile int lastSent;
    static volatile long lastSentAt;
    /** Run on the main thread after any of the above changed. Main thread only. */
    static Runnable onChange;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable NOTIFY = new Runnable() {
        @Override
        public void run() {
            if (onChange != null) onChange.run();
        }
    };

    private static void changed() {
        MAIN.removeCallbacks(NOTIFY);
        MAIN.post(NOTIFY);
    }

    /** Counts the stored lines if that was not done yet in this process. */
    static void refresh(Context context) {
        if (!configured() || !Prefs.telemetry(context) || waiting >= 0) return;
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                if (waiting >= 0) return;
                try {
                    waiting = store(app).count();
                    waitingDays = store(app).days();
                    changed();
                } catch (Exception e) {
                    Log.w(TAG, "telemetry: " + e);
                }
            }
        });
    }

    /** False for builds made without a PostHog key, such as local builds. */
    static boolean configured() {
        return !BuildConfig.POSTHOG_KEY.isEmpty();
    }

    static void log(Context context, final String line) {
        if (!configured() || !Prefs.telemetry(context)) return;
        final Context app = context.getApplicationContext();
        final long now = System.currentTimeMillis();
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    // The switch may have been turned off since this line was queued for the worker.
                    if (!Prefs.telemetry(app)) {
                        deleteStored(app);
                        return;
                    }
                    TelemetryStore s = store(app);
                    migrate(app, s);
                    s.append(s.day(now), event(app, line, s.timestamp(now)).toString());
                    waiting = waiting < 0 ? s.count() : waiting + 1;
                    waitingDays = s.days();
                    changed();
                    // After a network failure, new lines wait for the backoff or for flush().
                    if (!sendScheduled && SystemClock.elapsedRealtime() >= retryAt) {
                        sendScheduled = true;
                        WORKER.schedule(new Runnable() {
                            @Override
                            public void run() {
                                sendScheduled = false;
                                sendQueued(app);
                            }
                        }, SEND_DELAY_S, TimeUnit.SECONDS);
                    }
                } catch (Exception e) {
                    Log.w(TAG, "telemetry: " + e);
                }
            }
        });
    }

    /** Returns the number of lines sent, or -1 if sending failed and the rest stays stored. */
    private static int sendQueued(final Context app) {
        int sent;
        try {
            if (!Prefs.telemetry(app)) {
                deleteStored(app);
                return 0;
            }
            TelemetryStore s = store(app);
            migrate(app, s);
            sent = s.send(new TelemetryStore.Sender() {
                @Override
                public boolean enabled() {
                    return Prefs.telemetry(app);
                }

                @Override
                public TelemetryStore.Outcome send(List<String> events) {
                    if (!sending) {
                        sendDone = 0;
                        sendTotal = Math.max(waiting, events.size());
                        sending = true;
                    }
                    changed();
                    TelemetryStore.Outcome outcome = post(events);
                    if (outcome != TelemetryStore.Outcome.FAILED) {
                        sendDone += events.size();
                        sendTotal = Math.max(sendTotal, sendDone);
                        if (waiting >= 0) waiting = Math.max(0, waiting - events.size());
                    }
                    changed();
                    return outcome;
                }
            }, s.day(System.currentTimeMillis()));
            if (!Prefs.telemetry(app)) deleteStored(app);
        } catch (Exception e) {
            Log.w(TAG, "telemetry: " + e);
            sent = -1;
        }
        if (sent < 0) {
            backoffMs = TelemetryStore.nextBackoff(backoffMs);
            retryAt = SystemClock.elapsedRealtime() + backoffMs;
        } else {
            backoffMs = 0;
            retryAt = 0;
        }
        if (sent > 0) {
            lastSent = sent;
            lastSentAt = System.currentTimeMillis();
        }
        // Lines dropped by the limits are not subtracted anywhere: an empty store puts the number right.
        if (store != null) {
            waitingDays = store.days();
            if (waitingDays == 0) waiting = 0;
        }
        failed = sent < 0;
        sending = false;
        changed();
        return sent;
    }

    /**
     * Sends what is stored, on the worker so it cannot race log(), whatever the backoff. Blocks until done; call it off
     * the main thread. Returns the number of lines sent, or -1 if sending failed.
     */
    static int flush(Context context) throws InterruptedException, ExecutionException {
        if (!configured()) return 0;
        final Context app = context.getApplicationContext();
        return WORKER.submit(new Callable<Integer>() {
            @Override
            public Integer call() {
                return sendQueued(app);
            }
        }).get();
    }

    /** Drops anything not sent yet and forgets the install id; called when the user switches diagnostics off. */
    static void clear(Context context) {
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                deleteStored(app);
                Prefs.clearInstallId(app);
            }
        });
    }

    private static JSONObject event(Context app, String line, String timestamp) throws JSONException {
        JSONObject properties = new JSONObject();
        properties.put("line", line);
        properties.put("app_version", MainActivity.versionName(app));
        properties.put("android_sdk", Build.VERSION.SDK_INT);
        properties.put("model", Build.MODEL);
        // Anonymous event: PostHog must not build a person profile from it.
        properties.put("$process_person_profile", false);
        JSONObject event = new JSONObject();
        event.put("event", "log");
        // Lets PostHog drop the copy when a batch is sent twice.
        event.put("uuid", UUID.randomUUID().toString());
        event.put("distinct_id", Prefs.installId(app));
        event.put("timestamp", timestamp);
        event.put("properties", properties);
        return event;
    }

    /** Called on the main thread with the code to quote, or null when the upload failed. */
    interface UploadResult {
        void done(String code);
    }

    private static final int UPLOAD_PART_CHARS = 200 * 1024;
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    /**
     * Sends the given log files, in order, as "log_upload" events in parts of at most 200 KB, all tagged with one short
     * code the user can quote. Only on the user's tap, with or without Share diagnostics.
     */
    static void uploadLog(Context context, final List<File> files, final UploadResult result) {
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                String code = null;
                try {
                    StringBuilder text = new StringBuilder();
                    synchronized (LogFile.class) {
                        for (File f : files) {
                            if (f.exists()) text.append(new String(readAll(f), "UTF-8"));
                        }
                    }
                    java.security.SecureRandom random = new java.security.SecureRandom();
                    StringBuilder c = new StringBuilder();
                    for (int i = 0; i < 6; i++) c.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
                    int parts = Math.max(1, (text.length() + UPLOAD_PART_CHARS - 1) / UPLOAD_PART_CHARS);
                    List<String> events = new java.util.ArrayList<String>();
                    String now = store(app).timestamp(System.currentTimeMillis());
                    for (int i = 0; i < parts; i++) {
                        JSONObject properties = new JSONObject();
                        properties.put("code", c.toString());
                        properties.put("part", i + 1);
                        properties.put("parts", parts);
                        properties.put("text", text.substring(i * UPLOAD_PART_CHARS,
                                Math.min(text.length(), (i + 1) * UPLOAD_PART_CHARS)));
                        properties.put("app_version", MainActivity.versionName(app));
                        properties.put("android_sdk", Build.VERSION.SDK_INT);
                        properties.put("model", Build.MODEL);
                        properties.put("$process_person_profile", false);
                        JSONObject event = new JSONObject();
                        event.put("event", "log_upload");
                        event.put("uuid", UUID.randomUUID().toString());
                        event.put("distinct_id", "upload-" + c);
                        event.put("timestamp", now);
                        event.put("properties", properties);
                        events.add(event.toString());
                    }
                    if (post(events) == TelemetryStore.Outcome.SENT) code = c.toString();
                } catch (Exception e) {
                    Log.w(TAG, "upload: " + e);
                }
                final String shown = code;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        result.done(shown);
                    }
                });
            }
        });
    }

    private static byte[] readAll(File f) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        java.io.FileInputStream in = new java.io.FileInputStream(f);
        try {
            byte[] buf = new byte[8192];
            for (int n = in.read(buf); n > 0; n = in.read(buf)) out.write(buf, 0, n);
        } finally {
            in.close();
        }
        return out.toByteArray();
    }

    private static TelemetryStore.Outcome post(List<String> events) {
        JSONArray batch = new JSONArray();
        int bad = 0;
        for (String item : events) {
            try {
                batch.put(new JSONObject(item));
            } catch (JSONException e) {
                bad++;
            }
        }
        if (bad > 0) Log.w(TAG, "telemetry: skipped " + bad + " bad lines");
        if (batch.length() == 0) return TelemetryStore.Outcome.REJECTED;
        try {
            JSONObject body = new JSONObject();
            body.put("api_key", BuildConfig.POSTHOG_KEY);
            body.put("batch", batch);

            HttpURLConnection c = (HttpURLConnection) new URL(BuildConfig.POSTHOG_HOST + "/batch/").openConnection();
            try {
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setRequestMethod("POST");
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("User-Agent", "nostartstop");
                c.setDoOutput(true);
                OutputStream out = c.getOutputStream();
                try {
                    out.write(body.toString().getBytes("UTF-8"));
                } finally {
                    out.close();
                }
                int status = c.getResponseCode();
                TelemetryStore.Outcome outcome = TelemetryStore.outcome(status);
                if (outcome != TelemetryStore.Outcome.SENT) Log.w(TAG, "telemetry: HTTP " + status);
                return outcome;
            } finally {
                c.disconnect();
            }
        } catch (IOException e) {
            Log.w(TAG, "telemetry: " + e);
            return TelemetryStore.Outcome.FAILED;
        } catch (JSONException e) {
            Log.w(TAG, "telemetry: " + e);
            return TelemetryStore.Outcome.REJECTED;
        }
    }

    /**
     * Moves the lines of the single queue file used by earlier versions into the day files. The file is renamed first and
     * deleted whatever happens, so a failure part way loses the rest of it instead of adding the same lines twice.
     */
    private static void migrate(Context app, TelemetryStore s) {
        File old = new File(app.getFilesDir(), OLD_QUEUE);
        File moving = new File(app.getFilesDir(), OLD_QUEUE + ".moving");
        try {
            // A leftover moving file was cut short by a crash and is partly stored already: finally deletes it unread.
            if (!old.exists()) return;
            if (!old.renameTo(moving)) {
                old.delete();
                return;
            }
            String today = s.day(System.currentTimeMillis());
            BufferedReader r = new BufferedReader(new FileReader(moving));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    try {
                        s.add(TelemetryStore.dayOfTimestamp(new JSONObject(line).optString("timestamp"), today), line);
                    } catch (JSONException e) {
                        // Not an event: dropped.
                    }
                }
            } finally {
                r.close();
            }
        } catch (IOException e) {
            Log.w(TAG, "telemetry: migrating the old queue: " + e);
        } finally {
            moving.delete();
        }
    }

    private static void deleteStored(Context app) {
        waiting = 0;
        waitingDays = 0;
        failed = false;
        lastSentAt = 0;
        changed();
        store(app).deleteAll();
        new File(app.getFilesDir(), OLD_QUEUE).delete();
        new File(app.getFilesDir(), OLD_QUEUE + ".moving").delete();
    }

    private static TelemetryStore store(Context app) {
        if (store == null) {
            store = new TelemetryStore(new File(app.getFilesDir(), DIR), new TelemetryStore.Limits(),
                    new TelemetryStore.Warnings() {
                        @Override
                        public void warn(String message) {
                            Log.w(TAG, "telemetry: " + message);
                        }
                    });
        }
        return store;
    }
}
