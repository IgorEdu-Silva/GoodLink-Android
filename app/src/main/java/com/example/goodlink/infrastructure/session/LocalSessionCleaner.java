package com.example.goodlink.infrastructure.session;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.goodlink.infrastructure.firebase.FirebaseInitializer;
import com.example.goodlink.infrastructure.firebase.user.BlockedUsers;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;

public final class LocalSessionCleaner {
    private LocalSessionCleaner() {}

    @NonNull
    public static Task<Void> clear(@NonNull Context context) {
        Context app = context.getApplicationContext();
        new LoginStateStorage(app).setLogin(false);
        BlockedUsers.clear();
        return clearFirestoreCache();
    }

    @NonNull
    public static Task<Void> clearCache(@NonNull Context context) {
        deleteContents(context.getApplicationContext().getCacheDir());
        return clearFirestoreCache();
    }

    private static void deleteContents(File dir) {
        File[] files = dir == null ? null : dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) deleteContents(file);
            file.delete();
        }
    }

    private static Task<Void> clearFirestoreCache() {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        return firestore.terminate()
                .continueWithTask(t -> firestore.clearPersistence())
                .continueWith(t -> {
                    FirebaseInitializer.configureFirestore();
                    return null;
                });
    }
}
