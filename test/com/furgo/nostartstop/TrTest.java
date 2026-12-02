package com.furgo.nostartstop;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class TrTest {
    private static final String LITERAL = "\"(?:[^\"\\\\]|\\\\.)*\"";
    private static final Pattern LOOKUP = Pattern.compile("Tr\\.t\\(\\s*(" + LITERAL + "(?:\\s*\\+\\s*" + LITERAL
            + ")*)");
    private static final Pattern PIECE = Pattern.compile(LITERAL);
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\d+\\}");

    public static void main(String[] args) throws Exception {
        check("languages", Tr.CODES.length, Tr.NAMES.length);

        // Every row: one non-empty text per language, the same placeholders, each English text once.
        Set<String> english = new HashSet<String>();
        for (String[][] rows : new String[][][]{Strings.ROWS, HelpText.ROWS}) {
            for (String[] row : rows) {
                if (row.length != Tr.CODES.length) fail("\"" + row[0] + "\" has " + row.length + " columns");
                if (!english.add(row[0])) fail("\"" + row[0] + "\" is in the table twice");
                for (int i = 1; i < row.length; i++) {
                    if (row[i] == null || row[i].trim().isEmpty()) fail("\"" + row[0] + "\" has no " + Tr.CODES[i]);
                    check("placeholders of \"" + row[0] + "\" in " + Tr.CODES[i], placeholders(row[i]),
                            placeholders(row[0]));
                }
            }
        }

        // Every text the code looks up is in the table; chips and tags are looked up from these names.
        List<String> keys = new ArrayList<String>();
        for (File f : new File("src/com/furgo/nostartstop").listFiles()) {
            if (!f.getName().endsWith(".java")) continue;
            Matcher m = LOOKUP.matcher(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
            while (m.find()) {
                StringBuilder key = new StringBuilder();
                Matcher p = PIECE.matcher(m.group(1));
                while (p.find()) key.append(unescape(p.group().substring(1, p.group().length() - 1)));
                keys.add(key.toString());
            }
        }
        if (keys.size() < 100) fail("found only " + keys.size() + " lookups in src");
        keys.add("MATCHES THIS HEAD UNIT");
        keys.add("TESTED");
        keys.add("UNTESTED");
        keys.add("ASSUMED");
        keys.add("FROM THE CAR");
        keys.add("SENT");
        for (String label : Marks.LABELS) keys.add(label);
        for (String k : keys) {
            if (!Tr.has(k)) fail("no translations for \"" + k + "\"");
        }
        for (String chip : CarSetup.chips("topway:961", CarSetup.PSA_RAISE)) check("chip " + chip, Tr.has(chip), true);

        // English by default, which the other tests rely on; an unknown language falls back to it.
        check("default", Tr.code(), "en");
        check("English text", Tr.t("Close"), "Close");
        check("not in the table", Tr.t("Not a key {0}", 7), "Not a key 7");
        Tr.use("ca");
        check("Catalan", Tr.t("Close"), "Tanca");
        check("Catalan with arguments", Tr.t("Step {0} of {1}", 2, 4), "Pas 2 de 4");
        Tr.use("xx");
        check("unknown language", Tr.code(), "en");
        Tr.use("de");
        check("German", Tr.t("Close"), "Schließen");
        Tr.use("en");

        check("system language", Tr.resolve("", "es"), "es");
        check("system language not offered", Tr.resolve("", "ja"), "en");
        check("chosen over the system", Tr.resolve("fr", "es"), "fr");
        check("nothing known", Tr.resolve(null, null), "en");
        System.out.println("TrTest passed (" + english.size() + " texts, " + keys.size() + " lookups)");
    }

    private static Set<String> placeholders(String s) {
        Set<String> out = new TreeSet<String>();
        Matcher m = PLACEHOLDER.matcher(s);
        while (m.find()) out.add(m.group());
        return out;
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\') {
                out.append(c);
                continue;
            }
            char n = s.charAt(++i);
            if (n == 'u') {
                out.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                i += 4;
            } else if (n == 'n') {
                out.append('\n');
            } else {
                out.append(n);
            }
        }
        return out.toString();
    }

    private static void check(String name, Object got, Object want) {
        if (!got.equals(want)) fail(name + ": expected " + want + " but got " + got);
    }

    private static void fail(String message) {
        System.err.println("TrTest: " + message);
        System.exit(1);
    }
}
