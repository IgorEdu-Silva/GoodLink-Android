package com.example.goodlink.feature.auth.ui.resetpass;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.firebase.auth.FireBaseAuthenticate;
import com.example.goodlink.infrastructure.firebase.database.FireBaseDataBase;
import android.content.Context;
import com.example.goodlink.infrastructure.session.FontSettingsRepositoryImplementation;
import com.example.goodlink.infrastructure.ui.font.FontScaleApplier;

public class ResetPassActivity extends AppCompatActivity implements ResetPassController.Ui {

    // Aplica o tamanho de fonte salvo (Aparência) a esta tela; o Application sozinho não repassa a escala às Activities.
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(FontScaleApplier.wrap(base, new FontSettingsRepositoryImplementation(base).getFontSize()));
    }


    private EditText emailForReset;
    private ResetPassController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_pass);
        // targetSdk 36: o app desenha atrás das barras do sistema; o conteúdo recebe o espaço delas.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forumScreen), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        emailForReset = findViewById(R.id.EmailForReset);
        Button confirmReset = findViewById(R.id.ConfirmReset);
        ImageButton backToLogin = findViewById(R.id.BackToLogin);

        // services
        FireBaseDataBase database = new FireBaseDataBase();
        FireBaseAuthenticate authenticator = new FireBaseAuthenticate(database, this);
        controller = new ResetPassController(authenticator, this);

        // listeners
        confirmReset.setOnClickListener(v ->
                controller.submit(emailForReset.getText().toString().trim())
        );

        backToLogin.setOnClickListener(v -> ResetPassNavigator.toLogin(this));
    }

    @Override
    public void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void showToast(int messageRes, Object... formatArgs) {
        showToast(getString(messageRes, formatArgs));
    }

    @Override
    public void onNavigateBackToLogin() {
        ResetPassNavigator.toLogin(this);
    }
}
