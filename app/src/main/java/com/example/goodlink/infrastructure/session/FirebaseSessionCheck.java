package com.example.goodlink.infrastructure.session;

import com.example.goodlink.feature.forum.ui.login.LoginController;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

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
