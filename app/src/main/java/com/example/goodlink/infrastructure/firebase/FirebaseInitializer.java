// src/main/java/com/example/goodlink/infrastructure/firebase/FirebaseInitializer.java
package com.example.goodlink.infrastructure.firebase;

import android.app.Application;
import com.example.goodlink.BuildConfig;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.MemoryCacheSettings;
import com.google.firebase.appcheck.FirebaseAppCheck;

public final class FirebaseInitializer {
    private FirebaseInitializer() {}

    public static void init(Application app) {
        FirebaseApp.initializeApp(app);
        configureFirestore();
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            FirebaseAuth.getInstance().useEmulator("127.0.0.1", 9099);
        }
        FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(AppCheckProvider.factory());
    }

    /**
     * Ajusta a instância atual do Firestore. Chamado ao abrir o app e de novo depois que a sessão é
     * limpa (SEC-15), porque o Firestore cria uma instância nova depois de terminate().
     */
    public static void configureFirestore() {
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            // P3: testes instrumentados contra o Firebase Emulator (nunca tocam nos dados reais).
            // Cache só em memória para não misturar com dados reais guardados no aparelho.
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            firestore.useEmulator("127.0.0.1", 8080);
            firestore.setFirestoreSettings(new FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                    .build());
        }
    }
}