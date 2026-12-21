package com.example.goodlink.infrastructure.session;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.goodlink.infrastructure.firebase.FirebaseInitializer;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * SEC-15: ao sair da conta (ou excluí-la), apaga o que ficou do usuário no aparelho: o estado de
 * login e o cache local do Firestore (que guarda cópias dos dados privados dele, como e-mail e
 * favoritos). As preferências de ajuste do app (fonte, tema, notificações) ficam.
 */
public final class LocalSessionCleaner {
    private LocalSessionCleaner() {}

    @NonNull
    public static Task<Void> clear(@NonNull Context context) {
        Context app = context.getApplicationContext();
        new LoginStateStorage(app).setLogin(false);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        return firestore.terminate()
                .continueWithTask(t -> firestore.clearPersistence())
                .continueWith(t -> {
                    // Depois do terminate() o Firestore cria uma instância nova: aplica a configuração de novo.
                    FirebaseInitializer.configureFirestore();
                    return null;
                });
    }
}
