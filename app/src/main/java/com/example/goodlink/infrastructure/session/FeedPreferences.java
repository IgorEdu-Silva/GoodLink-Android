package com.example.goodlink.infrastructure.session;

import android.content.Context;
import android.preference.PreferenceManager;

public final class FeedPreferences {
    public static final String SORT_NONE = "none";
    public static final String SORT_DATE = "date";
    public static final String SORT_ALPHABETICAL = "alphabetical";
    public static final String SORT_LIKES = "likes";
    public static final String SORT_COMMENTS = "comments";

    public static final String LINKS_IN_APP = "in_app";
    public static final String LINKS_IN_BROWSER = "browser";

    private static final String KEY_DEFAULT_SORT = "feed_default_sort";
    private static final String KEY_OPEN_LINKS = "feed_open_links";
    private static final String KEY_CONFIRM_LINKS = "feed_confirm_links";
    private static final String KEY_COMPACT = "feed_compact";

    private FeedPreferences() {}

    public static String getDefaultSort(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(KEY_DEFAULT_SORT, SORT_NONE);
    }

    public static void setDefaultSort(Context context, String sort) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString(KEY_DEFAULT_SORT, sort).apply();
    }

    public static String getOpenLinks(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(KEY_OPEN_LINKS, LINKS_IN_BROWSER);
    }

    public static void setOpenLinks(Context context, String where) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString(KEY_OPEN_LINKS, where).apply();
    }

    public static boolean getConfirmLinks(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_CONFIRM_LINKS, false);
    }

    public static void setConfirmLinks(Context context, boolean confirm) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean(KEY_CONFIRM_LINKS, confirm).apply();
    }

    public static boolean getCompact(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_COMPACT, false);
    }

    public static void setCompact(Context context, boolean compact) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean(KEY_COMPACT, compact).apply();
    }
}
