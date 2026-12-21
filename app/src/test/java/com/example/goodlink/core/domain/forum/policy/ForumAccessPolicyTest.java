package com.example.goodlink.core.domain.forum.policy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodlink.core.domain.auth.AuthState;

import org.junit.Test;

/** SEC-07 no app: o anônimo só lê (sem botão de publicar e sem trocar de aba arrastando). */
public class ForumAccessPolicyTest {

    @Test
    public void anonimoNaoPublicaNemArrasta() {
        assertTrue(AuthState.ANONYMOUS.isAnonymous());
        assertFalse(ForumAccessPolicy.canUseFab(AuthState.ANONYMOUS));
        assertFalse(ForumAccessPolicy.canSwipePages(AuthState.ANONYMOUS));
    }

    @Test
    public void comContaPublicaEArrasta() {
        assertFalse(AuthState.AUTHENTICATED.isAnonymous());
        assertTrue(ForumAccessPolicy.canUseFab(AuthState.AUTHENTICATED));
        assertTrue(ForumAccessPolicy.canSwipePages(AuthState.AUTHENTICATED));
    }

    @Test
    public void anonimoAbreConfiguracoesParaPoderDesconectar() {
        assertTrue(ForumAccessPolicy.canAccessTab(1, AuthState.ANONYMOUS));
        assertFalse(AuthState.SIGNED_OUT.isAnonymous());
    }
}
