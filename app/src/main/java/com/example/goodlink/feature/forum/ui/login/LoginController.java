package com.example.goodlink.feature.forum.ui.login;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.StringRes;

import com.example.goodlink.R;

import com.example.goodlink.infrastructure.fcm.FcmTokenProvider;
import com.example.goodlink.infrastructure.firebase.auth.FireBaseAuthenticate;
import com.example.goodlink.infrastructure.session.LoginStateStorage;
import com.google.firebase.auth.FirebaseUser;

public final class LoginController {

    public interface Ui {
        void showToast(String message);
        void showToast(@StringRes int messageRes, Object... formatArgs);
        void onNavigateToForum();
        /** A marca "logado" ficou, mas a sessão do Firebase não vale mais: limpar e ficar no login. */
        void onSessionExpired();
    }

    /** Confere se a sessão do Firebase guardada no aparelho ainda é válida. */
    public interface SessionCheck {
        interface Callback { void onResult(boolean valid); }
        void check(Callback callback);
    }

    private final FireBaseAuthenticate authenticator;
    private final LoginStateStorage loginStateStorage;
    private final FcmTokenProvider tokenProvider;
    private final SessionCheck sessionCheck;
    private final Ui ui;

    public LoginController(
            FireBaseAuthenticate authenticator,
            LoginStateStorage loginStateStorage,
            FcmTokenProvider tokenProvider,
            SessionCheck sessionCheck,
            Ui ui
    ) {
        this.authenticator = authenticator;
        this.loginStateStorage = loginStateStorage;
        this.tokenProvider = tokenProvider;
        this.sessionCheck = sessionCheck;
        this.ui = ui;
    }

    public void loginWithEmail(String email, String senha, boolean keepLogged) {
        LoginValidator.Result result = LoginValidator.validate(email, senha);
        if (!result.ok) {
            ui.showToast(result.message);
            return;
        }

        authenticator.loginUser(email, senha, new FireBaseAuthenticate.AuthenticationListener() {
            @Override public void onLoginSuccess(FirebaseUser user) {
                if (keepLogged) loginStateStorage.setLogin(true);
                ui.onNavigateToForum();
            }

            @Override public void onLoginFailure(String errorMessage) {
                ui.showToast(errorMessage);
                Log.e("LoginController", errorMessage);
            }
        });
    }

    public void loginWithGoogleToken(String idToken) {
        if (idToken == null || idToken.trim().isEmpty()) {
            ui.showToast(R.string.erro_ao_autenticar_com_google);
            return;
        }

        authenticator.signInWithGoogle(idToken, new FireBaseAuthenticate.GoogleSignInCallback() {
            @Override public void onSuccess(FirebaseUser user) {
                loginStateStorage.setLogin(true);

                tokenProvider.fetchAndPersist(new FcmTokenProvider.Callback() {
                    @Override public void onSuccess(String token) { ui.onNavigateToForum(); }
                    @Override public void onFailure(Exception e) {
                        ui.showToast(R.string.reinicie_o_aplicativo);
                        Log.e("LoginController", "Erro ao obter token FCM", e);
                    }
                });
            }

            @Override public void onFailure(String errorMessage) {
                ui.showToast(errorMessage);
                Log.e("LoginController", errorMessage);
            }
        });
    }

    // Antes bastava a marca "logado" no aparelho; sem usuário válido no Firebase o feed abria vazio
    // (as regras recusavam a leitura). Agora a sessão do Firebase também precisa valer.
    public void autoRedirectIfLogged() {
        if (!loginStateStorage.isLoggedIn()) return;
        sessionCheck.check(valid -> {
            if (valid) ui.onNavigateToForum();
            else ui.onSessionExpired();
        });
    }
}
