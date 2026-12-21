package com.example.goodlink.feature.auth.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.goodlink.R;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;

public class FragmentPageUserAccountResetPassword extends Fragment {
    private ImageButton btnBackAccountResetPassword;
    private Button btnConfirmAccountResetPassword;
    private EditText inputCurrentPassword, inputNewPassword;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_account_reset_password, container, false);

        initUI(view);
        hideUI(view);
        setupListener();

        return view;
    }

    private void initUI(View view) {
        btnBackAccountResetPassword = view.findViewById(R.id.btnBackAccountResetPassword);
        btnConfirmAccountResetPassword = view.findViewById(R.id.btnConfirmAccountResetPassword);
        inputCurrentPassword = view.findViewById(R.id.inputCurrentPassword);
        inputNewPassword = view.findViewById(R.id.inputNewPassword);
        btnConfirmAccountResetPassword.setEnabled(false);
    }

    private void hideUI(View view) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean hasPasswordProvider = false;
        if (user != null) {
            for (UserInfo info : user.getProviderData()) {
                if (EmailAuthProvider.PROVIDER_ID.equals(info.getProviderId())) {
                    hasPasswordProvider = true;
                    break;
                }
            }
        }
        if (!hasPasswordProvider) {
            view.findViewById(R.id.inputCurrentPassword).setEnabled(false);
            view.findViewById(R.id.inputNewPassword).setEnabled(false);
            Toast.makeText(requireContext(), R.string.redefinicao_de_senha_indisponivel, Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListener() {
        btnBackAccountResetPassword.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        TextWatcher passwordTextWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                checkPasswordMatchAndEnableButton();
            }
        };

        inputCurrentPassword.addTextChangedListener(passwordTextWatcher);
        inputNewPassword.addTextChangedListener(passwordTextWatcher);

        btnConfirmAccountResetPassword.setOnClickListener(v -> changePassword());
    }

    // O botão só depende do que foi digitado; a senha atual é conferida com o Firebase uma vez, no toque em Confirmar.
    // (Antes ela era enviada ao Firebase a cada letra, gerando tentativas de login erradas e o bloqueio "muitas tentativas".)
    private void checkPasswordMatchAndEnableButton() {
        String currentPassword = inputCurrentPassword.getText().toString().trim();
        String newPassword = inputNewPassword.getText().toString().trim();
        btnConfirmAccountResetPassword.setEnabled(
                !currentPassword.isEmpty() && !newPassword.isEmpty() && !currentPassword.equals(newPassword));
    }

    private void changePassword() {
        String currentPassword = inputCurrentPassword.getText().toString().trim();
        String newPassword = inputNewPassword.getText().toString().trim();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) return;
        // SEC-12: a nova senha segue a mesma política ativada no Firebase.
        if (!PasswordPolicy.isValid(newPassword)) {
            Toast.makeText(getContext(), R.string.senha_requisitos, Toast.LENGTH_LONG).show();
            return;
        }

        btnConfirmAccountResetPassword.setEnabled(false);
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
        user.reauthenticate(credential)
                .addOnSuccessListener(r -> user.updatePassword(newPassword).addOnCompleteListener(task -> {
                    if (!isAdded()) return;
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), R.string.senha_alterada_com_sucesso, Toast.LENGTH_SHORT).show();
                        requireActivity().getSupportFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(getContext(), R.string.erro_ao_alterar_a_senha, Toast.LENGTH_SHORT).show();
                        checkPasswordMatchAndEnableButton();
                    }
                }))
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    Toast.makeText(getContext(), R.string.senha_incorreta, Toast.LENGTH_SHORT).show();
                    checkPasswordMatchAndEnableButton();
                });
    }
}