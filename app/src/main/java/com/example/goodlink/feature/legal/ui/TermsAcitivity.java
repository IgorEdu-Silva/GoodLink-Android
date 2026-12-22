package com.example.goodlink.feature.legal.ui;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import android.content.Context;
import com.example.goodlink.infrastructure.session.FontSettingsRepositoryImplementation;
import com.example.goodlink.infrastructure.ui.font.FontScaleApplier;

public class TermsAcitivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(FontScaleApplier.wrap(base, new FontSettingsRepositoryImplementation(base).getFontSize()));
    }

    private ImageButton btnBackTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_termos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forumScreen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LegalTextRenderer.render(findViewById(R.id.containerTerms), R.raw.termos_uso);

        btnBackTerms = findViewById(R.id.btnBackTerms);
        btnBackTerms.setOnClickListener(v -> {
            finish();
            overridePendingTransition(MotionPreferences.anim(this, R.anim.slide_in_left), MotionPreferences.anim(this, R.anim.slide_out_right));
        });
    }

}