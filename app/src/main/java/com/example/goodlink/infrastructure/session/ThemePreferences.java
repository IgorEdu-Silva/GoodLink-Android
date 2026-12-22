package com.example.goodlink.infrastructure.session;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.goodlink.R;

public final class ThemePreferences {
    public static final String SYSTEM = "system";
    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_OLD_SYNC_THEME = "sync_theme";
    private static final String KEY_PURE_BLACK = "theme_pure_black";
    private static final String KEY_HIGH_CONTRAST = "theme_high_contrast";

    private ThemePreferences() {}

    public static String get(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String mode = prefs.getString(KEY_THEME_MODE, null);
        if (mode != null) return mode;
        return prefs.getBoolean(KEY_OLD_SYNC_THEME, true) ? SYSTEM : LIGHT;
    }

    public static void set(Context context, String mode) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString(KEY_THEME_MODE, mode).apply();
    }

    public static int toNightMode(String mode) {
        switch (mode) {
            case LIGHT: return AppCompatDelegate.MODE_NIGHT_NO;
            case DARK: return AppCompatDelegate.MODE_NIGHT_YES;
            default: return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }

    public static void apply(Context context) {
        AppCompatDelegate.setDefaultNightMode(toNightMode(get(context)));
    }

    public static boolean getPureBlack(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_PURE_BLACK, false);
    }

    public static void setPureBlack(Context context, boolean pureBlack) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean(KEY_PURE_BLACK, pureBlack).apply();
    }

    public static boolean getHighContrast(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_HIGH_CONTRAST, false);
    }

    public static void setHighContrast(Context context, boolean highContrast) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean(KEY_HIGH_CONTRAST, highContrast).apply();
    }

    public static final class ThemeOverlayApplier implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (night == Configuration.UI_MODE_NIGHT_YES && getPureBlack(activity)) {
                activity.getTheme().applyStyle(R.style.ThemeOverlay_GoodLink_PureBlack, true);
                Window window = activity.getWindow();
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (getHighContrast(activity)) {
                activity.getTheme().applyStyle(R.style.ThemeOverlay_GoodLink_HighContrast, true);
            }
            MotionPreferences.applyToActivity(activity);
        }

        @Override public void onActivityStarted(@NonNull Activity activity) {}
        @Override public void onActivityResumed(@NonNull Activity activity) {}
        @Override public void onActivityPaused(@NonNull Activity activity) {}
        @Override public void onActivityStopped(@NonNull Activity activity) {}
        @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
        @Override public void onActivityDestroyed(@NonNull Activity activity) {}
    }
}
