package com.furgo.nostartstop;

import java.util.ArrayList;
import java.util.List;

/**
 * The CAN box the user picked, and whether the app may send to it. Nothing is sent until the user confirms a pick
 * for what the head unit reports now (its detection); a change of the head unit's setting asks again. A pick that
 * differs from the detection is sent too, once the user confirmed it against a warning.
 * <p>
 * Detection: "topway:&lt;code&gt;" when the vendor car app names a profile, "fyt" or "microntek" for those head units
 * without it, "ambiguous" for a unit with both, else "none".
 * Choice: "psa_raise", "profile:&lt;code&gt;" for a profile {@link CarProfile#forBeta} drives, "fyt:psa_raise" or
 * "microntek:psa_raise" for PSA Raise over those head units' links, or "not_listed". A stable release offers only
 * "psa_raise", the one tested on a car; a beta or local build offers them all.
 */
final class CarSetup {
    static final int ASK = 0, SEND = 1, REFUSE = 2;
    static final String NONE = "none";
    static final String PSA_RAISE = "psa_raise";
    static final String FYT_PSA = "fyt:psa_raise";
    static final String MICRONTEK_PSA = "microntek:psa_raise";
    static final String NOT_LISTED = "not_listed";
    static final String FYT = "fyt", MICRONTEK = "microntek", BOTH = "ambiguous";
    private static final String TOPWAY = "topway:";
    private static final String PROFILE = "profile:";

    private CarSetup() {
    }

    /**
     * Betas ("X.Y.Z-beta.N") and local builds ("dev…") offer the beta CAN boxes. Anything else counts as stable, an
     * unreadable name included.
     */
    static boolean betaBuild(String versionName) {
        return versionName != null && (versionName.startsWith("dev") || versionName.contains("-beta."));
    }

    /** From the vendor car app's version name, or null when it is absent. */
    static String detection(String vendorVersion) {
        return detection(vendorVersion, Detection.Platform.NONE);
    }

    /** With the beta link this head unit has when the vendor car app names no profile. */
    static String detection(String vendorVersion, Detection.Platform other) {
        String code = CarProfile.code(vendorVersion);
        if (code != null) return TOPWAY + code;
        if (other == Detection.Platform.FYT) return FYT;
        if (other == Detection.Platform.MICRONTEK) return MICRONTEK;
        if (other == Detection.Platform.AMBIGUOUS) return BOTH;
        return NONE;
    }

    static String profileChoice(String code) {
        return PROFILE + code;
    }

    /** The profile code of a "profile:" choice, or null. */
    static String profileCode(String choice) {
        return choice != null && choice.startsWith(PROFILE) ? choice.substring(PROFILE.length()) : null;
    }

    /** The link a choice goes over: FYT or MICRONTEK for those, TOPWAY for the others, NONE for none. */
    static Detection.Platform platform(String choice) {
        if (FYT_PSA.equals(choice)) return Detection.Platform.FYT;
        if (MICRONTEK_PSA.equals(choice)) return Detection.Platform.MICRONTEK;
        if (PSA_RAISE.equals(choice) || driven(profileCode(choice)) != null) return Detection.Platform.TOPWAY;
        return Detection.Platform.NONE;
    }

    private static CarProfile driven(String code) {
        return code == null ? null : CarProfile.forBeta(code);
    }

    private static String detectedCode(String detection) {
        return detection != null && detection.startsWith(TOPWAY) ? detection.substring(TOPWAY.length()) : null;
    }

    /** Whether this build offers the choice. */
    static boolean available(String choice, boolean beta) {
        if (PSA_RAISE.equals(choice) || NOT_LISTED.equals(choice)) return true;
        return beta && platform(choice) != Detection.Platform.NONE;
    }

    /** confirmedDetection is the detection the choice was confirmed against; both are null until confirmed. */
    static int decide(String detection, String choice, String confirmedDetection, boolean beta) {
        if (choice == null || confirmedDetection == null) return ASK;
        if (!confirmedDetection.equals(detection) && !namedSince(detection, choice, confirmedDetection)) return ASK;
        if (!available(choice, beta)) return ASK;
        return NOT_LISTED.equals(choice) ? REFUSE : SEND;
    }

    /**
     * Confirmed while the head unit named no profile, which now names one the choice fits: nothing changed for the CAN
     * box, so no need to ask again. v0.23.0 missed the profile of non-system car apps and asked with none.
     */
    private static boolean namedSince(String detection, String choice, String confirmedDetection) {
        // A positive match only: a profile the app does not know asks again.
        return NONE.equals(confirmedDetection) && !NOT_LISTED.equals(choice) && matches(detection, choice);
    }

    /**
     * Why a choice may not suit this head unit, for the warning the user confirms, or null when it fits: PSA Raise
     * fits its own profile, no detection and codes the app does not know; the others fit only what they name.
     */
    static String mismatch(String detection, String choice) {
        if (choice == null || NOT_LISTED.equals(choice)) return null;
        String code = detectedCode(detection);
        boolean fits;
        if (PSA_RAISE.equals(choice)) {
            CarProfile p = code == null ? null : CarProfile.of(code);
            fits = !FYT.equals(detection) && !MICRONTEK.equals(detection) && !BOTH.equals(detection)
                    && (p == null || p == CarProfile.PSA_RAISE);
        } else if (FYT_PSA.equals(choice)) {
            fits = FYT.equals(detection);
        } else if (MICRONTEK_PSA.equals(choice)) {
            fits = MICRONTEK.equals(detection);
        } else {
            String wanted = profileCode(choice);
            fits = wanted != null && wanted.equals(code);
        }
        if (fits) return null;
        return detectionLabel(detection) + " The CAN box only understands the commands it was made for: "
                + choiceLabel(choice) + " may do nothing, or something else in the car.";
    }

    /** The choice to preselect: the last one when this build still offers it, else the detected one, or null. */
    static String suggestion(String detection, String last, boolean beta) {
        if (last != null && available(last, beta) && !NOT_LISTED.equals(last)) return last;
        String code = detectedCode(detection);
        String detected;
        if (FYT.equals(detection)) detected = FYT_PSA;
        else if (MICRONTEK.equals(detection)) detected = MICRONTEK_PSA;
        else if (BOTH.equals(detection)) detected = null;
        else if (code == null || CarProfile.of(code) == null || CarProfile.of(code) == CarProfile.PSA_RAISE) {
            detected = PSA_RAISE;
        } else detected = driven(code) != null ? profileChoice(code) : null;
        return detected != null && available(detected, beta) ? detected : null;
    }

    /** The choices this build offers, the detected one first, "not listed" last. */
    static String[] choices(String detection, boolean beta) {
        List<String> out = new ArrayList<>();
        String detected = suggestion(detection, null, beta);
        if (detected != null) out.add(detected);
        if (!out.contains(PSA_RAISE)) out.add(PSA_RAISE);
        if (beta) {
            for (CarProfile p : CarProfile.betaProfiles()) {
                String c = profileChoice(p.code);
                if (!out.contains(c)) out.add(c);
            }
            if (!out.contains(FYT_PSA)) out.add(FYT_PSA);
            if (!out.contains(MICRONTEK_PSA)) out.add(MICRONTEK_PSA);
        }
        out.add(NOT_LISTED);
        return out.toArray(new String[0]);
    }

    /** Whether a choice is one of the untested ones. */
    static boolean beta(String choice) {
        return !PSA_RAISE.equals(choice) && !NOT_LISTED.equals(choice);
    }

    static String choiceLabel(String choice) {
        if (PSA_RAISE.equals(choice)) return "PSA with a Raise CAN box (tested on a Citroën Jumpy)";
        if (FYT_PSA.equals(choice)) return "PSA with a Raise CAN box, FYT head unit (beta, untested)";
        if (MICRONTEK_PSA.equals(choice)) return "PSA with a Raise CAN box, Microntek head unit (beta, untested)";
        if (NOT_LISTED.equals(choice)) return "My car is not listed";
        CarProfile p = driven(profileCode(choice));
        if (p == null) return "Unknown choice";
        return "Profile " + p.code + ": " + p.name + " (beta, untested)";
    }

    /** The title of a choice's card on the setup screen and in the settings. */
    static String choiceTitle(String choice) {
        if (PSA_RAISE.equals(choice)) return Tr.t("PSA, Raise CAN box");
        if (FYT_PSA.equals(choice)) return Tr.t("PSA, Raise box on FYT");
        if (MICRONTEK_PSA.equals(choice)) return Tr.t("PSA, Raise box on Microntek");
        if (NOT_LISTED.equals(choice)) return Tr.t("My car is not listed");
        CarProfile p = driven(profileCode(choice));
        return p == null ? Tr.t("Unknown choice") : Tr.t("Profile {0}: {1}", p.code, p.name);
    }

    /** The line under {@link #choiceTitle}. */
    static String choiceSub(String choice) {
        if (PSA_RAISE.equals(choice)) return Tr.t("Tested on a Citroën Jumpy");
        if (FYT_PSA.equals(choice)) return Tr.t("FYT head unit (Teyes, Joying…)");
        if (MICRONTEK_PSA.equals(choice)) return Tr.t("Microntek head unit (Dasaita, Xtrons…)");
        if (NOT_LISTED.equals(choice)) return Tr.t("Nothing is sent to the car.");
        return driven(profileCode(choice)) == null ? "" : Tr.t("Topway head unit");
    }

    /**
     * Whether the head unit names this choice: its own profile code, or an FYT or Microntek unit for those. Unlike
     * {@link #mismatch}, no detection or an unknown code matches nothing.
     */
    static boolean matches(String detection, String choice) {
        if (FYT_PSA.equals(choice)) return FYT.equals(detection);
        if (MICRONTEK_PSA.equals(choice)) return MICRONTEK.equals(detection);
        String code = detectedCode(detection);
        if (code == null) return false;
        if (PSA_RAISE.equals(choice)) return CarProfile.of(code) == CarProfile.PSA_RAISE;
        return code.equals(profileCode(choice));
    }

    /** The chips on a choice's card, in order. */
    static String[] chips(String detection, String choice) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        if (matches(detection, choice)) out.add("MATCHES THIS HEAD UNIT");
        if (PSA_RAISE.equals(choice)) out.add("TESTED");
        if (beta(choice)) out.add("UNTESTED");
        return out.toArray(new String[0]);
    }

    /** The text of the setup screen's Confirm button; warning is the mismatch of the selected choice. */
    static String confirmLabel(String selected, String warning) {
        if (selected == null) return Tr.t("Choose a CAN box");
        if (warning != null) return Tr.t("Use anyway");
        return NOT_LISTED.equals(selected) ? Tr.t("Confirm: send nothing") : Tr.t("Confirm");
    }

    /** For the setup screen. */
    static String detectionLabel(String detection) {
        if (FYT.equals(detection)) return Tr.t("This looks like an FYT head unit (Teyes, Joying and others).");
        if (MICRONTEK.equals(detection)) return Tr.t("This looks like a Microntek head unit (Dasaita, Xtrons and others).");
        if (BOTH.equals(detection)) return Tr.t("This head unit has both FYT and Microntek CAN services.");
        String code = detectedCode(detection);
        if (code == null) return Tr.t("The head unit does not say which car it is set up for.");
        CarProfile p = CarProfile.of(code);
        if (p == null) return Tr.t("The head unit is set up for profile {0}, which the app does not know.", code);
        return Tr.t("The head unit is set up for profile {0}: {1}.", code, p.name);
    }

    /** Short, for the log. */
    static String detectionName(String detection) {
        if (FYT.equals(detection)) return "an FYT head unit";
        if (MICRONTEK.equals(detection)) return "a Microntek head unit";
        if (BOTH.equals(detection)) return "both FYT and Microntek";
        String code = detectedCode(detection);
        return code == null ? "no profile" : "profile " + code;
    }

    /** {@link #detectionName} for the screen, in the chosen language. */
    static String detectionShown(String detection) {
        if (FYT.equals(detection)) return Tr.t("an FYT head unit");
        if (MICRONTEK.equals(detection)) return Tr.t("a Microntek head unit");
        if (BOTH.equals(detection)) return Tr.t("both FYT and Microntek");
        String code = detectedCode(detection);
        return code == null ? Tr.t("no profile") : Tr.t("profile {0}", code);
    }

    /** {@link #why} for the screen, in the chosen language; also null while the choice was never confirmed. */
    static String whyShown(String detection, String choice, String confirmedDetection, boolean beta) {
        int d = decide(detection, choice, confirmedDetection, beta);
        if (d == SEND || choice == null || confirmedDetection == null) return null;
        if (d == REFUSE) return Tr.t("the car is not listed");
        if (!confirmedDetection.equals(detection)) {
            return Tr.t("the head unit changed from {0} to {1} since it was confirmed",
                    detectionShown(confirmedDetection), detectionShown(detection));
        }
        return available(choice, true) ? Tr.t("{0} is only in beta builds", choiceTitle(choice)) : null;
    }

    /** Why nothing may be sent, for the log, or null when it may. */
    static String why(String detection, String choice, String confirmedDetection, boolean beta) {
        int d = decide(detection, choice, confirmedDetection, beta);
        if (d == SEND) return null;
        if (d == ASK) {
            if (choice == null || confirmedDetection == null) return "not confirmed";
            if (!confirmedDetection.equals(detection)) {
                return "the head unit changed from " + detectionName(confirmedDetection) + " to "
                        + detectionName(detection) + " since it was confirmed";
            }
            return available(choice, true) ? choiceLabel(choice) + " is only in beta builds" : "not confirmed";
        }
        return "the car is not listed";
    }
}
