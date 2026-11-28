package com.furgo.nostartstop;

import java.net.URI;
import java.net.URISyntaxException;

/** Whether an APK URL from the GitHub API points at this repository's release downloads, and nowhere else. */
final class DownloadUrl {
    static final String PATH_PREFIX = "/lleirborras/android-start-stop/releases/download/";

    private DownloadUrl() {
    }

    static boolean valid(String url) {
        if (url == null) return false;
        URI u;
        try {
            u = new URI(url);
        } catch (URISyntaxException e) {
            return false;
        }
        String path = u.getPath(), raw = u.getRawPath();
        return "https".equals(u.getScheme()) && "github.com".equals(u.getHost()) && u.getUserInfo() == null
                && (u.getPort() == -1 || u.getPort() == 443) && u.getRawQuery() == null && u.getRawFragment() == null
                && path != null && raw != null && !raw.contains("..") && !path.contains("..")
                && path.equals(u.normalize().getPath()) && path.startsWith(PATH_PREFIX);
    }
}
