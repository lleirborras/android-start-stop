package com.furgo.nostartstop;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Process;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        applyLanguage(this);
        // Before anything touches TWUtil: the boot and watch services open it too.
        String beta = Prefs.withoutAdb(this) ? HiddenApi.exempt() : null;
        if (beta != null) LogFile.append(this, "beta: reach the car without adb failed: " + beta);
        LogFile.append(this, "process started, pid " + Process.myPid() + ", " + DeviceWatch.facts(this));
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Before the activities are rebuilt for a new system language.
        applyLanguage(this);
    }

    /** The Language setting, or the system's language for "System default"; English when the app lacks it. */
    static void applyLanguage(Context c) {
        Tr.use(Tr.resolve(Prefs.language(c), Resources.getSystem().getConfiguration().locale.getLanguage()));
    }
}
