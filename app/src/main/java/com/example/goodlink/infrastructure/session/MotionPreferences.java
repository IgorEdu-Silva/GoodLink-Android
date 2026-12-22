package com.example.goodlink.infrastructure.session;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.preference.PreferenceManager;

public final class MotionPreferences {
    private static final String KEY_REDUCE_MOTION = "reduce_motion";

    private MotionPreferences() {}

    public static boolean isReduced(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_REDUCE_MOTION, false);
    }

    public static void setReduced(Context context, boolean reduced) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean(KEY_REDUCE_MOTION, reduced).apply();
    }

    public static int anim(Context context, int animRes) {
        return isReduced(context) ? 0 : animRes;
    }

    public static void applyToActivity(Activity activity) {
        if (!isReduced(activity) || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return;
        activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0);
        activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0);
    }
}
