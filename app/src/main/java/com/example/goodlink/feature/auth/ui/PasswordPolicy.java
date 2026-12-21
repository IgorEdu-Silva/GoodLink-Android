package com.example.goodlink.feature.auth.ui;

/**
 * SEC-12: as mesmas exigências da política de senha ativada no Firebase Auth, conferidas no app antes de
 * enviar (cadastro e troca de senha). Assim a pessoa vê o que falta, em vez do erro genérico do Firebase.
 * Os símbolos aceitos são exatamente os da política do Firebase (o "+" e o "=", por exemplo, não contam).
 */
public final class PasswordPolicy {
    public static final int MIN_LENGTH = 12;
    public static final int MAX_LENGTH = 64;
    static final String SYMBOLS = "^$*.[]{}()?\"!@#%&/\\,><':;|_~`-";

    private PasswordPolicy() {}

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) return false;
        boolean lower = false, upper = false, digit = false, symbol = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= 'a' && c <= 'z') lower = true;
            else if (c >= 'A' && c <= 'Z') upper = true;
            else if (c >= '0' && c <= '9') digit = true;
            else if (SYMBOLS.indexOf(c) >= 0) symbol = true;
        }
        return lower && upper && digit && symbol;
    }
}
