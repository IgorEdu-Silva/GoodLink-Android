package com.example.goodlink.feature.auth.ui.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.TextView;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.MotionPreferences;

public class FragmentPageUserLanguage extends Fragment {
    ImageButton btnBackLanguage, flagBrasil, flagUS;
    TextView languageBrasil, languageUS;
    RadioButton btnFlagBrasil, btnFlagUS;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_language, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackLanguage = view.findViewById(R.id.btnBackLanguage);
        flagBrasil = view.findViewById(R.id.flagBrasil);
        flagUS = view.findViewById(R.id.flagUS);
        languageBrasil = view.findViewById(R.id.LanguageBrasil);
        languageUS = view.findViewById(R.id.languageUS);
        btnFlagBrasil = view.findViewById(R.id.btnFlagBrasil);
        btnFlagUS = view.findViewById(R.id.btnFlagUS);

        markCurrentLanguage();
    }

    private void markCurrentLanguage() {
        boolean isEnglish = "en".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
        btnFlagBrasil.setChecked(!isEnglish);
        btnFlagUS.setChecked(isEnglish);
    }

    private void setLanguage(String languageTag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
        markCurrentLanguage();
    }

    private void setupListener() {
        btnBackLanguage.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(
                            MotionPreferences.anim(requireContext(), R.anim.scale_in_reverse),
                            MotionPreferences.anim(requireContext(), R.anim.scale_out_reverse)
                    )
                    .replace(R.id.containerAccount, new FragmentPageUserSettings(), "UserSettings")
                    .commit();

            View container = requireActivity().findViewById(R.id.containerAccount);
            container.postDelayed(() -> container.setVisibility(View.INVISIBLE), 300);
        });

        View.OnClickListener choosePortuguese = v -> setLanguage("pt-BR");
        View.OnClickListener chooseEnglish = v -> setLanguage("en-US");
        flagBrasil.setOnClickListener(choosePortuguese);
        languageBrasil.setOnClickListener(choosePortuguese);
        btnFlagBrasil.setOnClickListener(choosePortuguese);
        flagUS.setOnClickListener(chooseEnglish);
        languageUS.setOnClickListener(chooseEnglish);
        btnFlagUS.setOnClickListener(chooseEnglish);
    }
}