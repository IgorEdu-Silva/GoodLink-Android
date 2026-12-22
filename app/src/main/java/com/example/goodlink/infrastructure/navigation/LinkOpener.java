package com.example.goodlink.infrastructure.navigation;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.ContextThemeWrapper;

import androidx.browser.customtabs.CustomTabsIntent;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.FeedPreferences;

public final class LinkOpener {
    private static final String TAG = "LinkOpener";

    private LinkOpener() {}

    public static void open(Context context, String url) {
        Uri uri = Uri.parse(url.trim());
        if (!FeedPreferences.getConfirmLinks(context)) {
            launch(context, uri);
            return;
        }

        String host = uri.getHost() != null ? uri.getHost() : url.trim();
        Context themed = new ContextThemeWrapper(context, R.style.CustomAlertDialog);
        AlertDialog dialog = new AlertDialog.Builder(themed)
                .setTitle(R.string.abrir_este_link)
                .setMessage(host + "\n\n" + url.trim())
                .setPositiveButton(R.string.abrir, (d, which) -> launch(context, uri))
                .setNegativeButton(R.string.cancelar, (d, which) -> d.dismiss())
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.border);
        }
        dialog.show();
    }

    private static void launch(Context context, Uri uri) {
        try {
            if (FeedPreferences.LINKS_IN_APP.equals(FeedPreferences.getOpenLinks(context))) {
                new CustomTabsIntent.Builder()
                        .setShowTitle(true)
                        .build()
                        .launchUrl(context, uri);
            } else {
                context.startActivity(new Intent(Intent.ACTION_VIEW, uri));
            }
        } catch (ActivityNotFoundException e) {
            Log.d(TAG, "Não é possível abrir a URL: " + uri);
        }
    }
}
