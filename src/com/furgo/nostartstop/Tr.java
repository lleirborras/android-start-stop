package com.furgo.nostartstop;

import java.util.HashMap;
import java.util.Map;

/**
 * The user's text in the chosen language, looked up by its English: {@link #t} returns the English itself until
 * {@link #use} picks another language, so the pure classes and their tests stay English. "{0}", "{1}"… are filled
 * from the arguments. Log lines are not looked up: they stay English for diagnostics.
 */
final class Tr {
    /** The languages, English first; each row of {@link Strings} and {@link HelpText} has one column per code. */
    static final String[] CODES = {"en", "ca", "es", "fr", "de", "it", "pt"};
    /** Each language in its own name, for the Language setting. */
    static final String[] NAMES = {"English", "Català", "Español", "Français", "Deutsch", "Italiano", "Português"};

    private static final Map<String, String[]> TABLE = new HashMap<String, String[]>();
    private static volatile int lang;

    static {
        for (String[][] rows : new String[][][]{Strings.ROWS, HelpText.ROWS}) {
            for (String[] row : rows) TABLE.put(row[0], row);
        }
    }

    private Tr() {
    }

    /** The code of a language this app has, or "en": stored is the setting, "" for the system's language. */
    static String resolve(String stored, String system) {
        String code = stored == null || stored.isEmpty() ? system : stored;
        return index(code) >= 0 ? code : "en";
    }

    static void use(String code) {
        lang = Math.max(0, index(code));
    }

    static String code() {
        return CODES[lang];
    }

    static int index(String code) {
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(code)) return i;
        }
        return -1;
    }

    static boolean has(String en) {
        return TABLE.containsKey(en);
    }

    /** Every row, for the test that checks each language has each text. */
    static Iterable<String[]> rows() {
        return TABLE.values();
    }

    static String t(String en, Object... args) {
        String[] row = TABLE.get(en);
        String s = row != null ? row[lang] : en;
        for (int i = 0; i < args.length; i++) s = s.replace("{" + i + "}", String.valueOf(args[i]));
        return s;
    }
}
