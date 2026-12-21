package com.example.goodlink.feature.auth.ui.register;

import androidx.annotation.StringRes;

import com.example.goodlink.R;
import com.example.goodlink.feature.auth.ui.PasswordPolicy;

public final class RegisterValidator {
    private RegisterValidator() {}

    public static ValidationResult validate(String nome, String email, String senha, boolean aceitouTermos) {
        if (isBlank(nome) || isBlank(email) || isBlank(senha)) {
            return ValidationResult.error(R.string.preencha_todos_os_campos);
        }
        if (!PasswordPolicy.isValid(senha)) {
            return ValidationResult.error(R.string.senha_requisitos);
        }
        if (!aceitouTermos) {
            return ValidationResult.error(R.string.aceite_os_termos);
        }
        return ValidationResult.ok();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static final class ValidationResult {
        public final boolean ok;
        @StringRes public final int message;

        private ValidationResult(boolean ok, @StringRes int message) {
            this.ok = ok;
            this.message = message;
        }

        public static ValidationResult ok() { return new ValidationResult(true, 0); }
        public static ValidationResult error(@StringRes int msg) { return new ValidationResult(false, msg); }
    }
}
