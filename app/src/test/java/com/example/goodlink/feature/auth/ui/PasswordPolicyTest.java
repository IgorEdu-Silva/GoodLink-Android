package com.example.goodlink.feature.auth.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** SEC-12: mesmas regras da política de senha do Firebase Auth. */
public class PasswordPolicyTest {

    @Test public void senhaQueCumpreTudo_valida() {
        assertTrue(PasswordPolicy.isValid("Senha-Forte-123"));
        assertTrue(PasswordPolicy.isValid("Abcdefghij1!"));          // exatamente 12
    }

    @Test public void curtaDemais_invalida() {
        assertFalse(PasswordPolicy.isValid("Abcdefgh1!"));            // 10
    }

    @Test public void longaDemais_invalida() {
        assertFalse(PasswordPolicy.isValid("Aa1!" + "x".repeat(61))); // 65
    }

    @Test public void faltandoCadaTipo_invalida() {
        assertFalse(PasswordPolicy.isValid("senha-forte-123"));       // sem maiúscula
        assertFalse(PasswordPolicy.isValid("SENHA-FORTE-123"));       // sem minúscula
        assertFalse(PasswordPolicy.isValid("Senha-Forte-abc"));       // sem número
        assertFalse(PasswordPolicy.isValid("SenhaForte1234"));        // sem símbolo
    }

    @Test public void simboloForaDaListaDoFirebase_naoConta() {
        assertFalse(PasswordPolicy.isValid("SenhaForte123+"));
        assertFalse(PasswordPolicy.isValid("SenhaForte123="));
        assertFalse(PasswordPolicy.isValid("SenhaForte123 "));
    }

    @Test public void nula_invalida() {
        assertFalse(PasswordPolicy.isValid(null));
    }
}
