package com.furgo.nostartstop;

/**
 * Whether a "listener: connected" or "listener: disconnected" line is worth logging. Android binds and unbinds the
 * listener several times around each ignition off, so only a change from the state last logged in this boot counts.
 */
final class ListenerLog {
    static final String CONNECTED = "connected", DISCONNECTED = "disconnected";

    private ListenerLog() {
    }

    /** lastState and lastBoot are what was logged last, or null; a new boot always logs. */
    static boolean changed(String lastState, String lastBoot, String state, String boot) {
        return !boot.equals(lastBoot) || !state.equals(lastState);
    }
}
