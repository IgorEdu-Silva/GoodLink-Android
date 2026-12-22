package com.example.goodlink.feature.forum.ui.popup;

import android.app.AlertDialog;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.firebase.user.BlockedUsers;

public final class BlockUserDialog {
    private BlockUserDialog() {}

    public static void show(@NonNull Context context, @NonNull String userId, @NonNull String userName,
                            @NonNull Runnable onBlocked) {
        String name = userName.trim().isEmpty() ? context.getString(R.string.este_usuario) : userName.trim();
        Context themed = new ContextThemeWrapper(context, R.style.CustomAlertDialog);
        AlertDialog dialog = new AlertDialog.Builder(themed)
                .setTitle(context.getString(R.string.bloquear_usuario_titulo, name))
                .setMessage(R.string.bloquear_usuario_mensagem)
                .setPositiveButton(R.string.bloquear, (d, which) ->
                        BlockedUsers.block(userId, name)
                                .addOnSuccessListener(x -> {
                                    Toast.makeText(context, context.getString(R.string.usuario_bloqueado, name),
                                            Toast.LENGTH_SHORT).show();
                                    onBlocked.run();
                                })
                                .addOnFailureListener(e -> Toast.makeText(context,
                                        R.string.erro_ao_bloquear, Toast.LENGTH_SHORT).show()))
                .setNegativeButton(R.string.cancelar, (d, which) -> d.dismiss())
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.border);
        }
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setFilterTouchesWhenObscured(true);
    }
}
