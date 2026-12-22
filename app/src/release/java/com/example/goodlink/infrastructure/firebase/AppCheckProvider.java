package com.example.goodlink.infrastructure.firebase;

import com.google.firebase.appcheck.AppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

final class AppCheckProvider {
    private AppCheckProvider() {}

    static AppCheckProviderFactory factory() {
        return PlayIntegrityAppCheckProviderFactory.getInstance();
    }
}
