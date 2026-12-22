package com.example.goodlink.feature.legal.ui;

import android.content.Context;
import android.text.util.Linkify;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.AttrRes;
import androidx.annotation.RawRes;

import com.google.android.material.color.MaterialColors;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

final class LegalTextRenderer {
    private LegalTextRenderer() {}

    static void render(LinearLayout container, @RawRes int rawRes) {
        Context ctx = container.getContext();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                ctx.getResources().openRawResource(rawRes), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("# ")) continue;
                if (line.startsWith("## ")) {
                    container.addView(text(ctx, line.substring(3),
                            com.google.android.material.R.attr.textAppearanceTitleMedium,
                            com.google.android.material.R.attr.colorOnSurface, 20, 8));
                } else if (line.startsWith("- ")) {
                    container.addView(text(ctx, "•  " + line.substring(2),
                            com.google.android.material.R.attr.textAppearanceBodyMedium,
                            com.google.android.material.R.attr.colorOnSurfaceVariant, 0, 6));
                } else {
                    container.addView(text(ctx, line,
                            com.google.android.material.R.attr.textAppearanceBodyMedium,
                            com.google.android.material.R.attr.colorOnSurfaceVariant, first ? 16 : 0, 8));
                }
                first = false;
            }
        } catch (IOException ignored) {
        }
    }

    private static TextView text(Context ctx, String s, @AttrRes int appearance, @AttrRes int color,
                                 int topDp, int bottomDp) {
        TextView tv = new TextView(ctx);
        TypedValue tvAppearance = new TypedValue();
        if (ctx.getTheme().resolveAttribute(appearance, tvAppearance, true)) {
            tv.setTextAppearance(tvAppearance.resourceId);
        }
        tv.setTextColor(MaterialColors.getColor(ctx, color, 0));
        tv.setLineSpacing(0, 1.15f);
        tv.setText(s);
        Linkify.addLinks(tv, Linkify.WEB_URLS | Linkify.EMAIL_ADDRESSES);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        float d = ctx.getResources().getDisplayMetrics().density;
        lp.topMargin = Math.round(topDp * d);
        lp.bottomMargin = Math.round(bottomDp * d);
        tv.setLayoutParams(lp);
        return tv;
    }
}
