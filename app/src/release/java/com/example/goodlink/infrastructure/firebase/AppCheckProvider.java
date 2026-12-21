package com.example.goodlink.infrastructure.firebase;

import com.google.firebase.appcheck.AppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

/** Build de release: App Check com Play Integrity. */
final class AppCheckProvider {
    private AppCheckProvider() {}

    static AppCheckProviderFactory factory() {
        return PlayIntegrityAppCheckProviderFactory.getInstance();
    }
}
