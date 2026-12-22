package com.example.goodlink.infrastructure.github;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.core.app.NotificationCompat;

import com.example.goodlink.BuildConfig;
import com.example.goodlink.R;
import com.example.goodlink.feature.forum.ui.ForumActivity;
import com.example.goodlink.infrastructure.notification.HelperNotification;
import com.example.goodlink.infrastructure.session.NotificationPreferences;

import java.util.List;

public final class UpdateNotifier {
    public static final String EXTRA_OPEN_NEWS = "open_news";

    private static final String PREFS = "update_check";
    private static final String KEY_LAST_CHECK = "last_check";
    private static final String KEY_NOTIFIED_TAG = "notified_tag";
    private static final long INTERVAL_MS = 24L * 60 * 60 * 1000;
    private static final int NOTIFICATION_ID = 1002;

    private UpdateNotifier() {}

    public static void maybeCheck(Context context) {
        Context app = context.getApplicationContext();
        if (!NotificationPreferences.isPushEnabled(app)) return;
        if (!HelperNotification.areNotificationsAllowed(app)) return;

        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - prefs.getLong(KEY_LAST_CHECK, 0) < INTERVAL_MS) return;
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply();

        GitHubReleases.fetch(new GitHubReleases.Callback() {
            @Override
            public void onResult(List<GitHubReleases.Release> releases) {
                if (releases.isEmpty()) return;
                GitHubReleases.Release latest = releases.get(0);
                if (!GitHubReleases.isNewer(latest.tag, BuildConfig.VERSION_NAME)) return;
                if (latest.tag.equals(prefs.getString(KEY_NOTIFIED_TAG, null))) return;
                show(app, latest);
                prefs.edit().putString(KEY_NOTIFIED_TAG, latest.tag).apply();
            }

            @Override
            public void onError(Exception e) {
            }
        });
    }

    private static void show(Context app, GitHubReleases.Release release) {
        NotificationManager nm = app.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationPreferences.ensureChannels(app);

        Intent intent = new Intent(app, ForumActivity.class)
                .putExtra(EXTRA_OPEN_NEWS, true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(app, NOTIFICATION_ID, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String version = release.tag.replaceFirst("^[vV]", "");
        nm.notify(NOTIFICATION_ID, new NotificationCompat.Builder(app, NotificationPreferences.CHANNEL_PUSH)
                .setSmallIcon(R.drawable.ic_goodlink)
                .setContentTitle(app.getString(R.string.nova_versao_titulo, version))
                .setContentText(app.getString(R.string.nova_versao_texto))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build());
    }
}
