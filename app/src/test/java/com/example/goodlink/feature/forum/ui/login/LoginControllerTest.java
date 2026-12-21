package com.example.goodlink.feature.forum.ui.login;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.goodlink.infrastructure.fcm.FcmTokenProvider;
import com.example.goodlink.infrastructure.firebase.auth.FireBaseAuthenticate;
import com.example.goodlink.infrastructure.session.LoginStateStorage;

import org.junit.Before;
import org.junit.Test;

/** Abrir o feed direto só com a marca "logado" E sessão válida no Firebase. */
public class LoginControllerTest {

    private LoginStateStorage storage;
    private LoginController.Ui ui;
    private Boolean sessaoValida;
    private boolean conferiu;
    private LoginController controller;

    @Before
    public void setUp() {
        storage = mock(LoginStateStorage.class);
        ui = mock(LoginController.Ui.class);
        LoginController.SessionCheck check = callback -> {
            conferiu = true;
            callback.onResult(sessaoValida);
        };
        controller = new LoginController(mock(FireBaseAuthenticate.class), storage,
                mock(FcmTokenProvider.class), check, ui);
    }

    @Test
    public void semMarcaDeLogado_ficaNoLoginSemConferir() {
        when(storage.isLoggedIn()).thenReturn(false);
        controller.autoRedirectIfLogged();
        verify(ui, never()).onNavigateToForum();
        verify(ui, never()).onSessionExpired();
        org.junit.Assert.assertFalse(conferiu);
    }

    @Test
    public void marcaESessaoValida_abreOFeed() {
        when(storage.isLoggedIn()).thenReturn(true);
        sessaoValida = true;
        controller.autoRedirectIfLogged();
        verify(ui).onNavigateToForum();
        verify(ui, never()).onSessionExpired();
    }

    @Test
    public void marcaSemSessaoValida_ficaNoLoginEAvisa() {
        when(storage.isLoggedIn()).thenReturn(true);
        sessaoValida = false;
        controller.autoRedirectIfLogged();
        verify(ui, never()).onNavigateToForum();
        verify(ui).onSessionExpired();
    }
}
