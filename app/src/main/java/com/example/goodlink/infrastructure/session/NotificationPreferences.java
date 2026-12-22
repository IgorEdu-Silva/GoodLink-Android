package com.example.goodlink.infrastructure.session;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;

import android.preference.PreferenceManager;

import com.example.goodlink.R;
import com.google.firebase.messaging.FirebaseMessaging;

public final class NotificationPreferences {
    public static final String KEY_ALL = "notif_all";
    public static final String KEY_ENGAGEMENT = "notif_engagement";
    public static final String KEY_PUSH = "notif_push";

    public static final String CHANNEL_ENGAGEMENT = "goodlink_engagement";
    public static final String CHANNEL_PUSH = "goodlink_announcements";

    private static final String[] OLD_CHANNELS = {"default_notification_channel_id", "MY_CHANNEL_ID"};

    private NotificationPreferences() {}

    private static SharedPreferences prefs(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c);
    }

    public static boolean getAll(Context c) { return prefs(c).getBoolean(KEY_ALL, true); }
    public static boolean getEngagement(Context c) { return prefs(c).getBoolean(KEY_ENGAGEMENT, true); }
    public static boolean getPush(Context c) { return prefs(c).getBoolean(KEY_PUSH, true); }

    public static boolean isEngagementEnabled(Context c) { return getAll(c) && getEngagement(c); }
    public static boolean isPushEnabled(Context c) { return getAll(c) && getPush(c); }

    public static void setAll(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_ALL, on).apply();
        applyPush(c);
    }

    public static void setEngagement(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_ENGAGEMENT, on).apply();
    }

    public static void setPush(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_PUSH, on).apply();
        applyPush(c);
    }

    public static void applyPush(Context c) {
        FirebaseMessaging fm = FirebaseMessaging.getInstance();
        if (isPushEnabled(c)) {
            fm.setAutoInitEnabled(true);
        } else {
            fm.setAutoInitEnabled(false);
            fm.deleteToken();
        }
    }

    public static void ensureChannels(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        for (String old : OLD_CHANNELS) nm.deleteNotificationChannel(old);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL_ENGAGEMENT,
                c.getString(R.string.notif_tipo_lembretes), NotificationManager.IMPORTANCE_DEFAULT));
        nm.createNotificationChannel(new NotificationChannel(CHANNEL_PUSH,
                c.getString(R.string.notif_tipo_avisos), NotificationManager.IMPORTANCE_DEFAULT));
    }
}
