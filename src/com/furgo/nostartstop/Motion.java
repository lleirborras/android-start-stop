package com.furgo.nostartstop;

import android.content.Context;
import android.provider.Settings;

/**
 * Android's animator duration scale, read at the start of each animation. Animators already scale their durations by
 * it; at 0 the screens jump to the end state instead of starting one. Timers that change behaviour, such as the hold
 * of the symbol, never depend on it.
 */
final class Motion {
    private Motion() {
    }

    static float scale(Context c) {
        try {
            return Settings.Global.getFloat(c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        } catch (RuntimeException e) {
            return 1f;
        }
    }

    static boolean on(Context c) {
        return scale(c) > 0;
    }
}
