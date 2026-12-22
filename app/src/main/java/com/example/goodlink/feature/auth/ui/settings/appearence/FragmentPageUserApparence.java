package com.example.goodlink.feature.auth.ui.settings.appearence;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import com.example.goodlink.feature.auth.ui.settings.FragmentPageUserSettings;
import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.FontSettingsRepositoryImplementation;
import com.example.goodlink.infrastructure.session.ThemePreferences;

import java.util.Map;
import java.util.WeakHashMap;

public class FragmentPageUserApparence extends Fragment {
    private ImageButton btnBackApparence, chanceFontSizeLess, chanceFontSizeMore;
    private Button btnResetDefault, btnConfirmChangeFontSize;

    private RadioGroup themeModeGroup;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch pureBlackToggle;
    private View pureBlackOption;
    private SeekBar chanceFontSize;
    private float pendingFontSize;
    private float savedFontSize = 14f;
    private final Map<TextView, Float> baseTextSizesPx = new WeakHashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_apparence, container, false);

        initUi(view);
        setupListener(view);
        bindThemeMode();
        bindPureBlack();
        savedFontSize = loadFontSize() > 0f ? loadFontSize() : 14f;
        chanceFontSize.setProgress((int) ((savedFontSize - 10f) * 5));

        return view;
    }

    private void initUi(View view) {
        btnBackApparence = view.findViewById(R.id.btnBackApparence);
        themeModeGroup = view.findViewById(R.id.themeModeGroup);
        pureBlackToggle = view.findViewById(R.id.pureBlackToggle);
        pureBlackOption = view.findViewById(R.id.pureBlackOption);
        chanceFontSize = view.findViewById(R.id.chanceFontSize);
        chanceFontSizeLess = view.findViewById(R.id.chanceFontSizeLess);
        chanceFontSizeMore = view.findViewById(R.id.chanceFontSizeMore);
        btnResetDefault = view.findViewById(R.id.ResetDefault);
        btnConfirmChangeFontSize = view.findViewById(R.id.ConfirmChangeFontSize);
    }

    private void setupListener(View rootView) {
        btnBackApparence.setOnClickListener(v -> {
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

        chanceFontSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                pendingFontSize = progress / 5f + 10;
                updateFontSize(rootView, pendingFontSize);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        chanceFontSizeLess.setOnClickListener(v -> {
            int current = chanceFontSize.getProgress();
            chanceFontSize.setProgress(Math.max(0, current - 5));
        });

        chanceFontSizeMore.setOnClickListener(v -> {
            int current = chanceFontSize.getProgress();
            chanceFontSize.setProgress(Math.min(100, current + 5));
        });

        btnConfirmChangeFontSize.setOnClickListener(v -> {
            saveFontSize(pendingFontSize);
            restartApp();
        });

        btnResetDefault.setOnClickListener(v -> {
            float defaultFontSize = 14f;
            chanceFontSize.setProgress((int) ((defaultFontSize - 10f) * 5));
            pendingFontSize = defaultFontSize;
            updateFontSize(rootView, pendingFontSize);
            saveFontSize(defaultFontSize);
            restartApp();
        });
    }

    private void bindPureBlack() {
        pureBlackToggle.setSaveEnabled(false);
        pureBlackToggle.setChecked(ThemePreferences.getPureBlack(requireContext()));
        pureBlackToggle.setOnCheckedChangeListener((button, checked) -> {
            ThemePreferences.setPureBlack(requireContext(), checked);
            int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (checked && night != Configuration.UI_MODE_NIGHT_YES) {
                themeModeGroup.check(R.id.themeModeDark);
            } else {
                requireActivity().recreate();
            }
        });
        pureBlackOption.setOnClickListener(v -> pureBlackToggle.toggle());
    }

    private void bindThemeMode() {
        for (int i = 0; i < themeModeGroup.getChildCount(); i++) {
            themeModeGroup.getChildAt(i).setSaveEnabled(false);
        }
        String mode = ThemePreferences.get(requireContext());
        themeModeGroup.check(ThemePreferences.DARK.equals(mode) ? R.id.themeModeDark
                : ThemePreferences.LIGHT.equals(mode) ? R.id.themeModeLight
                : R.id.themeModeSystem);
        themeModeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            View button = group.findViewById(checkedId);
            if (!(button instanceof android.widget.RadioButton) || !((android.widget.RadioButton) button).isChecked()) return;
            String chosen = checkedId == R.id.themeModeDark ? ThemePreferences.DARK
                    : checkedId == R.id.themeModeLight ? ThemePreferences.LIGHT
                    : ThemePreferences.SYSTEM;
            if (chosen.equals(ThemePreferences.get(requireContext()))) return;
            ThemePreferences.set(requireContext(), chosen);
            if (ThemePreferences.LIGHT.equals(chosen)) ThemePreferences.setPureBlack(requireContext(), false);
            AppCompatDelegate.setDefaultNightMode(ThemePreferences.toNightMode(chosen));
        });
    }

    private void restartApp() {
        if (getActivity() == null) return;

        Context context = getActivity().getApplicationContext();
        Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        if (intent == null) return;

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        Runtime.getRuntime().exit(0);
    }

    private void saveFontSize(float sizeSp) {
        SharedPreferences prefs = requireContext().getSharedPreferences("font_prefs", Context.MODE_PRIVATE);
        prefs.edit().putFloat("font_size", sizeSp).commit();
    }

    private float loadFontSize() {
        return new FontSettingsRepositoryImplementation(requireContext()).getFontSize();
    }

    private void updateFontSize(View view, float fontSizeSp) {
        float ratio = fontSizeSp / savedFontSize;
        applyPreviewScale(view, ratio);
    }

    private void applyPreviewScale(View view, float ratio) {
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            if (textView.getAutoSizeTextType() == TextView.AUTO_SIZE_TEXT_TYPE_NONE) {
                Float basePx = baseTextSizesPx.get(textView);
                if (basePx == null) {
                    basePx = textView.getTextSize();
                    baseTextSizesPx.put(textView, basePx);
                }
                textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, basePx * ratio);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyPreviewScale(group.getChildAt(i), ratio);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        View container = requireActivity().findViewById(R.id.containerAccount);
        Fragment current = getParentFragmentManager().findFragmentById(R.id.containerAccount);
        if (container != null && current != null && current != this
                && !"UserSettings".equals(current.getTag())) {
            container.setVisibility(View.VISIBLE);
        }
    }
}