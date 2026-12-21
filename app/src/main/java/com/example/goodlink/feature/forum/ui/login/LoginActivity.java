package com.example.goodlink.feature.forum.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.fcm.FCMMessagingService;
import com.example.goodlink.infrastructure.fcm.FcmTokenProvider;
import com.example.goodlink.infrastructure.firebase.auth.FireBaseAuthenticate;
import com.example.goodlink.infrastructure.firebase.database.FireBaseDataBase;
import com.example.goodlink.infrastructure.session.FirebaseSessionCheck;
import com.example.goodlink.infrastructure.session.LocalSessionCleaner;
import com.example.goodlink.infrastructure.session.LoginStateStorage;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import android.content.Context;
import com.example.goodlink.infrastructure.session.FontSettingsRepositoryImplementation;
import com.example.goodlink.infrastructure.ui.font.FontScaleApplier;
import com.google.android.material.color.MaterialColors;

public class LoginActivity extends AppCompatActivity implements LoginController.Ui {

    // Aplica o tamanho de fonte salvo (Aparência) a esta tela; o Application sozinho não repassa a escala às Activities.
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(FontScaleApplier.wrap(base, new FontSettingsRepositoryImplementation(base).getFontSize()));
    }


    private static final int RC_SIGN_IN_GOOGLE = 9001;

    private FireBaseAuthenticate authenticator;
    private LoginStateStorage loginStateStorage;
    private FcmTokenProvider fcmTokenProvider;
    private LoginController controller;

    private EditText editTextEmail;
    private EditText editTextPassword;
    private TextView btnRegisterPage;
    private TextView forgotPass;
    private CheckBox checkBoxLog;
    private Button btnLogin;
    private ImageButton btnGoogle;
    private ImageButton btnGitHub;
    private ImageButton btnAnonymous;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        initUI();
        setupInsets();
        setupLinks();
        setupServices();
        setupListeners();
    }

    private void initUI() {
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        checkBoxLog = findViewById(R.id.checkBoxLog);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegisterPage = findViewById(R.id.btnRegisterPage);
        forgotPass = findViewById(R.id.forgotePass);

        btnGoogle = findViewById(R.id.btnGoogle);
        btnGitHub = findViewById(R.id.btnGitHub);
        btnAnonymous = findViewById(R.id.btnAnonymous);
    }

    private void setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forumScreen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupLinks() {
        // Cor primária do tema (claro/escuro) no lugar do ciano fixo.
        int linkColor = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary, 0xFF0099DD);

        btnRegisterPage.setText(
                LoginTextLinks.buildRegisterLink(
                        btnRegisterPage.getText().toString(),
                        linkColor,
                        () -> LoginNavigator.toRegister(this)
                )
        );
        btnRegisterPage.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void setupServices() {
        FireBaseDataBase database = new FireBaseDataBase();
        authenticator = new FireBaseAuthenticate(database, this);

        loginStateStorage = new LoginStateStorage(this);
        fcmTokenProvider = new FcmTokenProvider(getApplicationContext(), new FCMMessagingService());

        controller = new LoginController(authenticator, loginStateStorage, fcmTokenProvider, new FirebaseSessionCheck(), this);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v ->
                controller.loginWithEmail(
                        editTextEmail.getText().toString().trim(),
                        editTextPassword.getText().toString(),
                        checkBoxLog.isChecked()
                )
        );

        btnGoogle.setOnClickListener(v -> signInWithGoogle());

        btnGitHub.setOnClickListener(v -> authenticator.signInWithGitHub(this));

        btnAnonymous.setOnClickListener(v -> authenticator.signInAnonymous(this));

        forgotPass.setOnClickListener(v -> LoginNavigator.toResetPass(this));
    }

    private void signInWithGoogle() {
        if (authenticator.getGoogleSignInClient() == null) {
            Log.e("LoginActivity", "GoogleSignInClient não configurado");
            showToast(R.string.erro_ao_configurar_google);
            return;
        }

        Intent signInIntent = authenticator.getGoogleSignInClient().getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN_GOOGLE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        controller.autoRedirectIfLogged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != RC_SIGN_IN_GOOGLE || data == null) return;

        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account == null) {
                showToast(R.string.erro_ao_autenticar_com_google);
                return;
            }

            String idToken = account.getIdToken();
            controller.loginWithGoogleToken(idToken);

        } catch (ApiException e) {
            Log.e("LoginActivity", "Erro na autenticação com Google: " + e.getStatusCode(), e);
            showToast(R.string.erro_ao_se_registrar_com_google);
        }
    }

    // LoginController.Ui
    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showToast(int messageRes, Object... formatArgs) {
        showToast(getString(messageRes, formatArgs));
    }

    @Override
    public void onNavigateToForum() {
        LoginNavigator.toForum(this);
    }

    @Override
    public void onSessionExpired() {
        FirebaseAuth.getInstance().signOut();
        LocalSessionCleaner.clear(this);
        showToast(R.string.sessao_expirada);
    }
}
