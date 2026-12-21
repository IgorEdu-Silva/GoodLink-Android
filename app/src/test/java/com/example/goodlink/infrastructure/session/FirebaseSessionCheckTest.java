package com.example.goodlink.infrastructure.session;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.firebase.FirebaseException;
import com.google.firebase.FirebaseNetworkException;

import org.junit.Test;

/** Quais erros do Firebase ao renovar o token indicam sessão que não vale mais. */
public class FirebaseSessionCheckTest {

    @Test public void contaApagadaOuSessaoExpirada_invalida() {
        assertTrue(FirebaseSessionCheck.isInvalidSession(new FirebaseException("An internal error has occurred. [ INVALID_REFRESH_TOKEN ]")));
        assertTrue(FirebaseSessionCheck.isInvalidSession(new FirebaseException("[ USER_NOT_FOUND ]")));
        assertTrue(FirebaseSessionCheck.isInvalidSession(new FirebaseException("[ TOKEN_EXPIRED ]")));
        assertTrue(FirebaseSessionCheck.isInvalidSession(new FirebaseException("[ USER_DISABLED ]")));
    }

    @Test public void semInternet_naoDerrubaASessao() {
        assertFalse(FirebaseSessionCheck.isInvalidSession(new FirebaseNetworkException("A network error has occurred")));
        assertFalse(FirebaseSessionCheck.isInvalidSession(null));
    }
}
