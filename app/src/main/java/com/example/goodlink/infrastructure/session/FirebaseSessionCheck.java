package com.example.goodlink.infrastructure.session;

import com.example.goodlink.feature.forum.ui.login.LoginController;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

/**
 * Confere se a sessão guardada no aparelho ainda vale no Firebase Auth antes de abrir o feed direto.
 * Inválida: não há usuário, ou o Firebase diz que a conta foi apagada/desativada ou a sessão expirou.
 * O token é renovado na hora (true) para pegar conta apagada mesmo com token ainda guardado.
 * Falha de rede (ou outro erro) não conta como inválida: o app continua abrindo offline, como antes.
 */
public final class FirebaseSessionCheck implements LoginController.SessionCheck {

    private static final String[] SESSION_ERRORS = {
            "INVALID_REFRESH_TOKEN", "USER_NOT_FOUND", "TOKEN_EXPIRED", "USER_DISABLED"
    };

    @Override
    public void check(LoginController.SessionCheck.Callback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            callback.onResult(false);
            return;
        }
        user.getIdToken(true).addOnCompleteListener(task ->
                callback.onResult(task.isSuccessful() || !isInvalidSession(task.getException())));
    }

    static boolean isInvalidSession(Exception e) {
        if (e instanceof FirebaseAuthInvalidUserException || e instanceof FirebaseAuthInvalidCredentialsException) {
            return true;
        }
        String message = e != null ? e.getMessage() : null;
        if (message == null) return false;
        for (String code : SESSION_ERRORS) {
            if (message.contains(code)) return true;
        }
        return false;
    }
}
