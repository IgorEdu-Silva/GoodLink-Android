package com.example.goodlink.core.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** SEC-24 / roadmap S4: só links web http/https são aceitos e abertos. */
public class WebUrlTest {

    @Test
    public void aceitaHttpEHttps() {
        assertTrue(WebUrl.isSafe("https://pt.wikipedia.org/wiki/Tetris"));
        assertTrue(WebUrl.isSafe("http://exemplo.com"));
        assertTrue(WebUrl.isSafe("  HTTPS://EXEMPLO.COM/caminho?x=1  "));
    }

    @Test
    public void recusaEsquemasPerigosos() {
        assertFalse(WebUrl.isSafe("javascript:alert(1)"));
        assertFalse(WebUrl.isSafe("intent://scan/#Intent;scheme=zxing;end"));
        assertFalse(WebUrl.isSafe("file:///sdcard/segredo.txt"));
        assertFalse(WebUrl.isSafe("content://com.android.contacts/contacts"));
        assertFalse(WebUrl.isSafe("market://details?id=x"));
    }

    @Test
    public void recusaLinksIncompletosOuInvalidos() {
        assertFalse(WebUrl.isSafe(null));
        assertFalse(WebUrl.isSafe(""));
        assertFalse(WebUrl.isSafe("   "));
        assertFalse(WebUrl.isSafe("exemplo.com"));
        assertFalse(WebUrl.isSafe("https://"));
        assertFalse(WebUrl.isSafe("https://exe mplo.com"));
        assertFalse(WebUrl.isSafe("https://exemplo.com/" + "a".repeat(600)));
    }

    @Test
    public void linkOpcionalVazioValeMasPreenchidoPrecisaSerSeguro() {
        assertTrue(WebUrl.isEmptyOrSafe(null));
        assertTrue(WebUrl.isEmptyOrSafe(""));
        assertTrue(WebUrl.isEmptyOrSafe("https://exemplo.com"));
        assertFalse(WebUrl.isEmptyOrSafe("javascript:alert(1)"));
    }
}
