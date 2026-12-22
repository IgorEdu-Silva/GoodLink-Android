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

    public static void configureFirestore() {
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            firestore.useEmulator("127.0.0.1", 8080);
            firestore.setFirestoreSettings(new FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                    .build());
        }
    }
}