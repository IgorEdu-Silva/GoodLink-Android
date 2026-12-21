package com.example.goodlink.infrastructure.firebase;

import com.google.firebase.appcheck.AppCheckProviderFactory;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

/**
 * Build de debug: provedor de debug do App Check. Na primeira execução ele escreve no logcat
 * um token de debug, que é cadastrado no Console do Firebase (App Check > Gerenciar tokens de debug).
 */
final class AppCheckProvider {
    private AppCheckProvider() {}

    static AppCheckProviderFactory factory() {
        return DebugAppCheckProviderFactory.getInstance();
    }
}
