package com.example.goodlink.core.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public final class WebUrl {
    private WebUrl() { }

    public static boolean isSafe(String url) {
        if (url == null) return false;
        String trimmed = url.trim();
        if (trimmed.isEmpty() || trimmed.length() > 500) return false;
        try {
            URI uri = new URI(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null) return false;
            scheme = scheme.toLowerCase(Locale.ROOT);
            if (!scheme.equals("http") && !scheme.equals("https")) return false;
            String host = uri.getHost();
            return host != null && !host.isEmpty();
        } catch (URISyntaxException e) {
            return false;
        }
    }

    public static boolean isEmptyOrSafe(String url) {
        return url == null || url.trim().isEmpty() || isSafe(url);
    }
}
