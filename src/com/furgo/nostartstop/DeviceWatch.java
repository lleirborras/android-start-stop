package com.furgo.nostartstop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;

/** Logs head unit power and network facts, to learn how it behaves across ignition cycles. No car data. */
final class DeviceWatch {
    private final Context context;
    private final CanBox.Listener out;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final long NETWORK_SETTLE_MS = 1000;
    private static final int MAX_NETWORK_LINES = 50;
    private static int networkLines;   // per process, so a flapping link cannot flood the log
    private String lastNetwork;
    private boolean started;

    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent intent) {
            String action = intent.getAction();
            String up = BootId.up(SystemClock.elapsedRealtime());
            if (Intent.ACTION_SHUTDOWN.equals(action)) out.onLog("shutdown, " + up);
            else out.onLog((Intent.ACTION_SCREEN_ON.equals(action) ? "screen on, " : "screen off, ") + up);
        }
    };

    private ConnectivityManager.NetworkCallback callback;

    DeviceWatch(Context context, CanBox.Listener out) {
        this.context = context;
        this.out = out;
    }

    /** For example "boot count 7, up 42 s, network down". */
    static String facts(Context c) {
        int count = -1;
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                count = Settings.Global.getInt(c.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
            }
        } catch (Throwable ignored) {
        }
        return BootId.facts(count, SystemClock.elapsedRealtime()) + ", " + networkNow(c);
    }

    /**
     * Version name of the vendor app com.tw.car, which names the CAN box profile, or null when it is absent or not
     * trusted, see {@link CarProfile#vendorTrusted}.
     */
    @SuppressWarnings("deprecation")
    static String vendorCarVersion(Context c) {
        // One snapshot, so the version read is from the package whose certificate was checked.
        android.content.pm.PackageInfo pi;
        try {
            pi = c.getPackageManager().getPackageInfo(CarProfile.VENDOR_PACKAGE,
                    android.content.pm.PackageManager.GET_SIGNATURES);
        } catch (Throwable e) {
            return null;
        }
        boolean system = isSystem(pi.applicationInfo);
        // Topway units ship com.tw.car as a normal app; TWUtil is in the framework there, no app can add it.
        if (!CarProfile.vendorTrusted(system, !system && topway(), system ? null : sha256(pi.signatures))) return null;
        return pi.versionName;
    }

    /** The head unit's platform and car app, read now. */
    static Detection detect(Context c) {
        return new Detection(topway(), installed(c, OtherLink.Fyt.PACKAGE), installed(c, OtherLink.Microntek.PACKAGE),
                vendorCarVersion(c));
    }

    /** TWUtil is a framework class on Topway units; loaded, not initialised. */
    private static boolean topway() {
        try {
            Class.forName("android.tw.john.TWUtil", false, DeviceWatch.class.getClassLoader());
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private static boolean present(Context c, String pkg) {
        try {
            c.getPackageManager().getApplicationInfo(pkg, 0);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** "system", "not a system app" or "absent", with its signing certificate's SHA-256 prefix, for the log. */
    static String vendorCarKind(Context c) {
        if (!present(c, CarProfile.VENDOR_PACKAGE)) return "absent";
        return (installed(c, CarProfile.VENDOR_PACKAGE) ? "system" : "not a system app") + ", cert "
                + certPrefix(certSha256(c, CarProfile.VENDOR_PACKAGE));
    }

    /** The first 8 bytes, for the log. */
    private static String certPrefix(String sha256) {
        return sha256 == null ? "?" : sha256.substring(0, 16);
    }

    /** The SHA-256 of the package's first signing certificate, in lowercase hex, or null. */
    @SuppressWarnings("deprecation")
    private static String certSha256(Context c, String pkg) {
        try {
            return sha256(c.getPackageManager().getPackageInfo(pkg, android.content.pm.PackageManager.GET_SIGNATURES)
                    .signatures);
        } catch (Throwable e) {
            return null;
        }
    }

    private static String sha256(android.content.pm.Signature[] sigs) {
        try {
            byte[] d = java.security.MessageDigest.getInstance("SHA-256").digest(sigs[0].toByteArray());
            StringBuilder b = new StringBuilder();
            for (byte x : d) b.append(String.format(java.util.Locale.ROOT, "%02x", x & 0xff));
            return b.toString();
        } catch (Throwable e) {
            return null;
        }
    }

    /** Only as part of the system: a sideloaded copy of a vendor app does not make this that head unit. */
    private static boolean installed(Context c, String pkg) {
        try {
            return isSystem(c.getPackageManager().getApplicationInfo(pkg, 0));
        } catch (Throwable e) {
            return false;
        }
    }

    private static boolean isSystem(ApplicationInfo info) {
        return info != null && (info.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0;
    }

    /** What the head unit reports for the car setup, see {@link CarSetup#detection}. */
    static String carDetection(Context c) {
        return detect(c).carSetup();
    }

    /** True when Android reports a connected network, or when it cannot tell. */
    static boolean online(Context c) {
        return !networkNow(c).equals("network down");
    }

    private static String networkNow(Context c) {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected() ? "network up (" + type(info) + ")" : "network down";
        } catch (Throwable e) {
            return "network unknown";
        }
    }

    private static String type(NetworkInfo info) {
        switch (info.getType()) {
            case ConnectivityManager.TYPE_WIFI: return "wifi";
            case ConnectivityManager.TYPE_MOBILE: return "cellular";
            case ConnectivityManager.TYPE_ETHERNET: return "ethernet";
            case ConnectivityManager.TYPE_BLUETOOTH: return "bluetooth";
            case ConnectivityManager.TYPE_VPN: return "vpn";
            default: return "other";
        }
    }

    void start() {
        if (started) return;
        started = true;
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_SCREEN_ON);
        // From Android 9 the shutdown broadcast only reaches receivers registered at run time; before, ShutdownReceiver gets it.
        if (Build.VERSION.SDK_INT >= 28) f.addAction(Intent.ACTION_SHUTDOWN);
        context.registerReceiver(screen, f);
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        lastNetwork = networkNow(context);
        callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                changed();
            }

            @Override
            public void onLost(Network network) {
                changed();
            }
        };
        try {
            cm.registerNetworkCallback(new NetworkRequest.Builder().build(), callback);
        } catch (Throwable e) {
            callback = null;
            out.onLog("network watch unavailable: " + e);
        }
    }

    void stop() {
        if (!started) return;
        started = false;
        context.unregisterReceiver(screen);
        if (callback != null) {
            try {
                ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE))
                        .unregisterNetworkCallback(callback);
            } catch (Throwable ignored) {
            }
            callback = null;
        }
        handler.removeCallbacks(report);
    }

    /**
     * Called on ConnectivityManager's callback thread. Registering replays the networks already up, so only the
     * settled active network is logged.
     */
    private void changed() {
        handler.removeCallbacks(report);
        handler.postDelayed(report, NETWORK_SETTLE_MS);
    }

    private final Runnable report = new Runnable() {
        @Override
        public void run() {
            if (!started) return;
            String now = networkNow(context);
            if (now.equals(lastNetwork) || networkLines >= MAX_NETWORK_LINES) return;
            lastNetwork = now;
            networkLines++;
            out.onLog(now);
        }
    };
}
