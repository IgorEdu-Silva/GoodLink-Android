package com.example.goodlink.infrastructure.github;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GitHubReleases {
    private static final String API =
            "https://api.github.com/repos/IgorEdu-Silva/GoodLink-Android/releases?per_page=30";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    public static final class Release {
        public final String tag;
        public final String name;
        public final String body;
        public final String url;
        public final Date publishedAt;

        Release(String tag, String name, String body, String url, Date publishedAt) {
            this.tag = tag;
            this.name = name;
            this.body = body;
            this.url = url;
            this.publishedAt = publishedAt;
        }
    }

    public interface Callback {
        void onResult(List<Release> releases);
        void onError(Exception e);
    }

    private GitHubReleases() {}

    public static void fetch(Callback cb) {
        Handler main = new Handler(Looper.getMainLooper());
        IO.execute(() -> {
            try {
                List<Release> list = parse(download());
                main.post(() -> cb.onResult(list));
            } catch (Exception e) {
                main.post(() -> cb.onError(e));
            }
        });
    }

    private static String download() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setConnectTimeout(10_000);
        c.setReadTimeout(10_000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            if (c.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + c.getResponseCode());
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append('\n');
            }
            return sb.toString();
        } finally {
            c.disconnect();
        }
    }

    private static List<Release> parse(String json) throws Exception {
        JSONArray arr = new JSONArray(json);
        List<Release> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o.optBoolean("draft") || o.optBoolean("prerelease")) continue;
            String tag = o.optString("tag_name");
            String name = o.optString("name");
            out.add(new Release(tag, name.isEmpty() ? tag : name, o.optString("body"),
                    o.optString("html_url"), parseDate(o.optString("published_at"))));
        }
        Collections.sort(out, (a, b) -> {
            if (a.publishedAt == null || b.publishedAt == null) return 0;
            return b.publishedAt.compareTo(a.publishedAt);
        });
        return out;
    }

    private static Date parseDate(String iso) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            return f.parse(iso);
        } catch (ParseException e) {
            return null;
        }
    }

    public static boolean isNewer(String tag, String installed) {
        int[] a = numbers(tag);
        int[] b = numbers(installed);
        if (a.length == 0) return false;
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] numbers(String v) {
        if (v == null) return new int[0];
        String clean = v.trim().replaceFirst("^[vV]", "").split("[-+ ]")[0];
        if (clean.isEmpty()) return new int[0];
        String[] parts = clean.split("\\.");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i].replaceAll("\\D", ""));
            } catch (NumberFormatException e) {
                out[i] = 0;
            }
        }
        return out;
    }

    public static String notesFor(Release r, boolean english, String title) {
        String[] lines = r.body.replace("\r", "").split("\n");
        boolean hasMarkers = false;
        for (String l : lines) {
            String t = l.trim().toLowerCase(Locale.ROOT);
            if (t.startsWith(">") && (t.contains("english") || t.contains("português") || t.contains("portugues"))) {
                hasMarkers = true;
                break;
            }
        }
        StringBuilder sb = new StringBuilder();
        boolean include = !hasMarkers;
        for (String raw : lines) {
            String l = raw.trim();
            String low = l.toLowerCase(Locale.ROOT);
            if (l.startsWith(">")) {
                if (hasMarkers) {
                    if (low.contains("english")) include = english;
                    else if (low.contains("português") || low.contains("portugues")) include = !english;
                }
                continue;
            }
            if (!include) continue;
            String plain = l.replaceAll("^#+\\s*", "").replace("**", "").replace("__", "").trim();
            if (plain.isEmpty() || plain.equalsIgnoreCase(title)) continue;
            if (l.startsWith("- ") || l.startsWith("* ")) plain = "•  " + l.substring(2).replace("**", "").trim();
            if (sb.length() > 0) sb.append('\n');
            sb.append(plain);
        }
        return sb.toString();
    }
}
