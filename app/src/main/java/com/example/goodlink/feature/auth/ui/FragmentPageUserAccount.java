package com.example.goodlink.feature.auth.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import android.text.InputType;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.goodlink.feature.auth.ui.settings.FragmentPageUserSettings;
import com.example.goodlink.infrastructure.firebase.user.AccountDataEraser;
import com.example.goodlink.infrastructure.navigation.HelperNavigateToFragment;
import com.example.goodlink.infrastructure.session.LocalSessionCleaner;
import com.example.goodlink.R;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseUserMetadata;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.GithubAuthProvider;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.auth.UserInfo;

public class FragmentPageUserAccount extends Fragment {
    private static final long RECENT_LOGIN_MS = 5 * 60 * 1000L;
    private ImageButton btnBackAccount;
    private TextView accountUserName, accountUserNamePreview, accountEmail, accountEmailPreview, accountPassword, deleteAccount;
    private TextView accountProvidersPreview;
    private ActivityResultLauncher<Intent> googleReauthLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_account, container, false);

        initUi(view);
        setupListener();
        populateUserData();

        return view;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        googleReauthLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                        try {
                            String idToken = task.getResult(ApiException.class).getIdToken();
                            AuthCredential cred = GoogleAuthProvider.getCredential(idToken, null);
                            FirebaseAuth.getInstance().getCurrentUser()
                                    .reauthenticate(cred)
                                    .addOnSuccessListener(r -> deleteAccountNow())
                                    .addOnFailureListener(e -> Toast.makeText(requireContext(), R.string.reautenticacao_google_falhou, Toast.LENGTH_SHORT).show());
                        } catch (ApiException ex) {
                            Toast.makeText(requireContext(), R.string.reautenticacao_google_falhou, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void initUi(View view) {
        accountUserName = view.findViewById(R.id.accountUserName);
        accountUserNamePreview = view.findViewById(R.id.accountUserNamePreview);
        accountEmail = view.findViewById(R.id.accountEmail);
        accountEmailPreview = view.findViewById(R.id.accountEmailPreview);
        accountProvidersPreview = view.findViewById(R.id.accountProvidersPreview);
        accountPassword = view.findViewById(R.id.accountPassword);
        deleteAccount = view.findViewById(R.id.deleteAccount);
        btnBackAccount = view.findViewById(R.id.btnBackAccount);
    }

    private void setupListener() {
        btnBackAccount.setOnClickListener(v -> HelperNavigateToFragment.navigateBack(requireActivity(), new FragmentPageUserSettings(), "FragmentPageUserSettings"));

        accountPassword.setOnClickListener(view -> HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserAccountResetPassword(), "AccountResetPassword", true));

        Context context = new ContextThemeWrapper(requireContext(), R.style.CustomAlertDialog);

        deleteAccount.setFilterTouchesWhenObscured(true);
        deleteAccount.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle(R.string.confirmar_exclusao)
                    .setMessage(R.string.confirmar_exclusao_mensagem)
                    .setPositiveButton(R.string.excluir, (dialog, which) -> performAccountDeletion())
                    .setNegativeButton(R.string.cancelar, (dialog, which) -> dialog.dismiss());

            AlertDialog dialog = builder.create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.border);
            }
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setFilterTouchesWhenObscured(true);
        });
    }

    private void performAccountDeletion() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        if (signedInRecently(user)) {
            deleteAccountNow();
        } else {
            reauthenticateAndDelete(user);
        }
    }

    private static boolean signedInRecently(FirebaseUser user) {
        FirebaseUserMetadata metadata = user.getMetadata();
        return metadata != null
                && System.currentTimeMillis() - metadata.getLastSignInTimestamp() < RECENT_LOGIN_MS;
    }

    private void deleteAccountNow() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        Context app = requireContext().getApplicationContext();
        Activity activity = requireActivity();
        deleteAccount.setEnabled(false);
        Toast.makeText(app, R.string.excluindo_conta, Toast.LENGTH_SHORT).show();

        new AccountDataEraser(FirebaseFirestore.getInstance()).eraseAll(user.getUid())
                .onSuccessTask(x -> user.delete())
                .addOnSuccessListener(x -> {
                    FirebaseAuth.getInstance().signOut();
                    LocalSessionCleaner.clear(app).addOnCompleteListener(t -> {
                        Toast.makeText(app, R.string.conta_excluida_com_sucesso, Toast.LENGTH_SHORT).show();
                        activity.finish();
                    });
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) deleteAccount.setEnabled(true);
                    if (e instanceof FirebaseAuthRecentLoginRequiredException && isAdded()) {
                        reauthenticateAndDelete(user);
                    } else {
                        Toast.makeText(app, app.getString(R.string.erro_ao_excluir, e.getMessage()), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void reauthenticateAndDelete(FirebaseUser user) {
        for (UserInfo info : user.getProviderData()) {
            String provider = info.getProviderId();
            if (GoogleAuthProvider.PROVIDER_ID.equals(provider)) {
                GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build();
                GoogleSignInClient googleClient = GoogleSignIn.getClient(requireContext(), gso);
                Intent signInIntent = googleClient.getSignInIntent();
                googleReauthLauncher.launch(signInIntent);
                return;
            }
            if (GithubAuthProvider.PROVIDER_ID.equals(provider)) {
                OAuthProvider.Builder providerBuilder = OAuthProvider.newBuilder("github.com");
                FirebaseAuth.getInstance()
                        .startActivityForSignInWithProvider(
                                requireActivity(), providerBuilder.build()
                        )
                        .addOnSuccessListener(authResult -> deleteAccountNow())
                        .addOnFailureListener(err -> Toast.makeText(requireContext(), R.string.falha_ao_reautenticar_github, Toast.LENGTH_SHORT).show());
                return;
            }
        }

        promptEmailPasswordReauth(user);
    }

    private void promptEmailPasswordReauth(FirebaseUser user) {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.reautenticar)
                .setMessage(R.string.digite_sua_senha_atual)
                .setView(input)
                .setPositiveButton("OK", (d, w) -> {
                    String pwd = input.getText().toString();
                    AuthCredential cred = EmailAuthProvider.getCredential(user.getEmail(), pwd);
                    user.reauthenticate(cred)
                            .addOnSuccessListener(r -> deleteAccountNow())
                            .addOnFailureListener(e -> Toast.makeText(requireContext(), R.string.senha_incorreta, Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private String providersText(FirebaseUser user) {
        if (user.isAnonymous()) return getString(R.string.entrada_visitante);
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        for (com.google.firebase.auth.UserInfo info : user.getProviderData()) {
            switch (info.getProviderId()) {
                case "password": names.add(getString(R.string.entrada_email_senha)); break;
                case "google.com": names.add("Google"); break;
                case "github.com": names.add("GitHub"); break;
                default: break;
            }
        }
        return names.isEmpty() ? getString(R.string.entrada_desconhecida) : android.text.TextUtils.join(", ", names);
    }

    @SuppressLint("SetTextI18n")
    private void populateUserData() {
        Log.d("FragmentDebug", "populateUserData chamado");

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String userName = user.getDisplayName();
            String email = user.getEmail();

            accountUserNamePreview.setText(userName != null ? userName : getString(R.string.nome_nao_disponivel));
            accountEmailPreview.setText(email != null ? email : getString(R.string.email_nao_disponivel));
            accountProvidersPreview.setText(providersText(user));
        } else {
            accountUserNamePreview.setText(R.string.usuario_nao_logado);
            accountEmailPreview.setText(R.string.usuario_nao_logado);
            accountProvidersPreview.setText(R.string.usuario_nao_logado);
        }
    }

}
