package com.furgo.nostartstop;

import java.util.Locale;

/**
 * Frame 58 of the PSA Raise CAN box: the car's active warnings, a count then one code per warning. Codes are those of
 * the vendor car app's warning list (raise_check_list); only the ones whose meaning is clear there are named, the
 * rest are logged as their code. The log keeps English whatever the language.
 */
final class CarWarnings {
    static final int FRAME = 58;

    private static final String[] NAMES = new String[0x88];

    static {
        NAMES[0x05] = "door auto-lock on";
        NAMES[0x07] = "doors locked";
        NAMES[0x08] = "doors unlocked";
        NAMES[0x0b] = "engine temperature fault";
        NAMES[0x0c] = "coolant low";
        NAMES[0x0d] = "engine oil low";
        NAMES[0x0e] = "engine oil pressure fault";
        NAMES[0x0f] = "brake system fault";
        NAMES[0x11] = "a door, boot, bonnet, rear window or fuel flap open";
        NAMES[0x18] = "parking brake on";
        NAMES[0x19] = "parking brake released";
        NAMES[0x1b] = "brake pads worn";
        NAMES[0x1c] = "parking brake fault";
        NAMES[0x1e] = "ABS fault";
        NAMES[0x1f] = "ESP/ASR fault";
        NAMES[0x27] = "battery charging fault";
        NAMES[0x28] = "tyre pressure low";
        NAMES[0x31] = "ice risk";
        NAMES[0x33] = "washer fluid low";
        NAMES[0x34] = "fuel low";
        NAMES[0x36] = "key battery low";
        NAMES[0x3c] = "front seat belt not fastened";
        NAMES[0x3d] = "rear seat belt not fastened";
        NAMES[0x3e] = "left rear seat belt not fastened";
        NAMES[0x3f] = "right rear seat belt not fastened";
        NAMES[0x4f] = "ESP off";
        NAMES[0x53] = "boot open";
        NAMES[0x54] = "fuel flap open";
        NAMES[0x55] = "right rear door open";
        NAMES[0x56] = "left rear door open";
        NAMES[0x57] = "right front door open";
        NAMES[0x58] = "left front door open";
        NAMES[0x85] = "anti-pollution system fault";
    }

    private CarWarnings() {
    }

    /** What a frame 58 says, as " (car warnings: …)" to follow the raw bytes, or "" for a frame it cannot read. */
    static String describe(int id, byte[] b) {
        if (id != FRAME || b == null || b.length == 0) return "";
        int count = b[0] & 0xFF;
        if (count == 0) return " (car warnings: none)";
        if (count > b.length - 1) return "";
        StringBuilder s = new StringBuilder(" (car warnings: ");
        for (int k = 1; k <= count; k++) {
            int code = b[k] & 0xFF;
            if (k > 1) s.append(", ");
            String name = code < NAMES.length ? NAMES[code] : null;
            s.append(name != null ? name : String.format(Locale.ROOT, "code %02X", code));
        }
        return s.append(')').toString();
    }
}
