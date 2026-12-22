package com.example.goodlink.infrastructure.locale;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

public final class PortugueseResources {
    private PortugueseResources() {}

    public static Resources get(Context context) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(new Locale("pt", "BR"));
        return context.createConfigurationContext(config).getResources();
    }
}
