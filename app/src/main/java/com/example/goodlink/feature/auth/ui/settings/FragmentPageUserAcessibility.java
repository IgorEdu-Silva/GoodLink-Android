package com.example.goodlink.feature.auth.ui.settings;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Switch;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.ThemePreferences;

@android.annotation.SuppressLint("UseSwitchCompatOrMaterialCode")
public class FragmentPageUserAcessibility extends Fragment {
    ImageButton btnBackAcessibility;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_acessibility, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackAcessibility = view.findViewById(R.id.btnBackAcessibility);

        Switch highContrastToggle = view.findViewById(R.id.highContrastToggle);
        highContrastToggle.setSaveEnabled(false);
        highContrastToggle.setChecked(ThemePreferences.getHighContrast(requireContext()));
        highContrastToggle.setOnCheckedChangeListener((button, checked) -> {
            ThemePreferences.setHighContrast(requireContext(), checked);
            requireActivity().recreate();
        });
        view.findViewById(R.id.highContrastOption).setOnClickListener(v -> highContrastToggle.toggle());

        Switch reduceMotionToggle = view.findViewById(R.id.reduceMotionToggle);
        reduceMotionToggle.setSaveEnabled(false);
        reduceMotionToggle.setChecked(MotionPreferences.isReduced(requireContext()));
        reduceMotionToggle.setOnCheckedChangeListener((button, checked) ->
                MotionPreferences.setReduced(requireContext(), checked));
        view.findViewById(R.id.reduceMotionOption).setOnClickListener(v -> reduceMotionToggle.toggle());

    }

    private void setupListener() {
        btnBackAcessibility.setOnClickListener(v -> {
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
    }
}