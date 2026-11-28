package com.furgo.nostartstop;

/** Plain-Java test, no test framework: run by test.sh, exits non-zero on the first failure. */
public class DownloadUrlTest {
    private static final String OK = "https://github.com/lleirborras/android-start-stop/releases/download/v0.21.0/"
            + "nostartstop-v0.21.0.apk";

    public static void main(String[] args) {
        check("release asset", OK, true);
        check("port 443", OK.replace("github.com/", "github.com:443/"), true);
        check("http", OK.replace("https:", "http:"), false);
        check("other host", OK.replace("github.com", "evil.com"), false);
        check("look-alike host", OK.replace("github.com", "github.com.evil.com"), false);
        check("user info", OK.replace("https://", "https://github.com@"), false);
        check("other port", OK.replace("github.com/", "github.com:8443/"), false);
        check("other repo", OK.replace("android-start-stop", "other"), false);
        check("dot dot", "https://github.com/lleirborras/android-start-stop/releases/download/../../x/y.apk", false);
        check("encoded dot dot",
                "https://github.com/lleirborras/android-start-stop/releases/download/%2e%2e/%2e%2e/x/y.apk", false);
        check("query", OK + "?x=1", false);
        check("fragment", OK + "#x", false);
        check("not a URL", "https://github.com/ bad", false);
        check("null", null, false);
        System.out.println("DownloadUrlTest passed");
    }

    private static void check(String name, String url, boolean want) {
        if (DownloadUrl.valid(url) != want) throw new AssertionError(name + ": expected " + want + " for " + url);
    }
}
