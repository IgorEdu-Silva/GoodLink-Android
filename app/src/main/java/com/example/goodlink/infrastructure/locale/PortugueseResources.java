package com.example.goodlink.infrastructure.locale;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Recursos sempre em português, independente do idioma escolhido no app.
 * Usado para os valores gravados no Firestore (categoria, avaliação e motivo da denúncia),
 * que continuam em português para não misturar idiomas nos dados.
 */
public final class PortugueseResources {
    private PortugueseResources() {}

    public static Resources get(Context context) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(new Locale("pt", "BR"));
        return context.createConfigurationContext(config).getResources();
    }
}
