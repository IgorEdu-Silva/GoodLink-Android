package com.example.goodlink.feature.forum.ui.login;

import android.text.TextUtils;

import androidx.annotation.StringRes;

import com.example.goodlink.R;

public final class LoginValidator {
    private LoginValidator(){}

    public static Result validate(String email, String senha) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(senha)) {
            return Result.error(R.string.preencha_todos_os_campos);
        }
        return Result.ok();
    }

    public static final class Result {
        public final boolean ok;
        @StringRes public final int message;

        private Result(boolean ok, @StringRes int message) { this.ok = ok; this.message = message; }
        public static Result ok() { return new Result(true, 0); }
        public static Result error(@StringRes int msg) { return new Result(false, msg); }
    }
}
