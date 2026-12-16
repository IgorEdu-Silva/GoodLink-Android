package com.example.goodlink.feature.auth.ui.resetpass;

import android.text.TextUtils;

import androidx.annotation.StringRes;

import com.example.goodlink.R;

public final class ResetPassValidator {
    private ResetPassValidator(){}

    public static Result validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return Result.error(R.string.insira_seu_email);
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
