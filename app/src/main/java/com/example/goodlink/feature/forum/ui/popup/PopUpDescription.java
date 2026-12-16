package com.example.goodlink.feature.forum.ui.popup;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.example.goodlink.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;

public class PopUpDescription extends DialogFragment {
    private String fullDescriptionText;
    private static final String FULL_DESCRIPTION_KEY = "fullDescription";
    private static final String FULLSCREEN_KEY = "fullscreen";
    // No modo pop-up, a altura acompanha o texto até esta fração da tela; passou disso, o texto rola.
    private static final float MAX_POPUP_HEIGHT = 0.6f;

    private boolean fullscreen;
    private View rootView;
    private MaterialButton fullscreenButton;

    public PopUpDescription() {
    }

    public static PopUpDescription newInstance(String fullDescription) {
        PopUpDescription fragment = new PopUpDescription();
        Bundle args = new Bundle();
        args.putString(FULL_DESCRIPTION_KEY, fullDescription);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.customDialogStyle);
        setCancelable(false);
        if (savedInstanceState != null) {
            fullscreen = savedInstanceState.getBoolean(FULLSCREEN_KEY, false);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_pop_up_description, container, false);

        // Cores e fundo vêm do tema M3 (layout + customDialogStyle), nos modos claro e escuro.
        TextView fullDescriptionTextView = rootView.findViewById(R.id.fullDescription);
        Button closeButton = rootView.findViewById(R.id.closeButton);
        fullscreenButton = rootView.findViewById(R.id.fullscreenButton);

        if (getArguments() != null) {
            fullDescriptionText = getArguments().getString(FULL_DESCRIPTION_KEY);
        }

        if (fullDescriptionTextView != null) {
            fullDescriptionTextView.setText(fullDescriptionText);
        }

        closeButton.setOnClickListener(v -> dismiss());
        fullscreenButton.setOnClickListener(v -> {
            fullscreen = !fullscreen;
            applyWindowSize();
        });

        return rootView;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(FULLSCREEN_KEY, fullscreen);
    }

    @Override
    public void onStart() {
        super.onStart();
        applyWindowSize();
    }

    // Pop-up: 90% da largura e altura do texto (até MAX_POPUP_HEIGHT da tela). Tela cheia: a tela toda.
    private void applyWindowSize() {
        if (getDialog() == null || getDialog().getWindow() == null || getActivity() == null) return;
        Window window = getDialog().getWindow();

        fullscreenButton.setIconResource(fullscreen ? R.drawable.ic_close_fullscreen : R.drawable.ic_open_in_full);
        fullscreenButton.setContentDescription(getString(fullscreen ? R.string.sair_da_tela_cheia : R.string.tela_cheia));

        if (fullscreen) {
            window.setBackgroundDrawable(new ColorDrawable(MaterialColors.getColor(rootView,
                    com.google.android.material.R.attr.colorSurfaceContainerHigh)));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            return;
        }

        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        int dialogWidth = (int) (displayMetrics.widthPixels * 0.9);
        int maxHeight = (int) (displayMetrics.heightPixels * MAX_POPUP_HEIGHT);

        rootView.measure(
                View.MeasureSpec.makeMeasureSpec(dialogWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int dialogHeight = Math.min(rootView.getMeasuredHeight(), maxHeight);

        window.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dialog_background));
        window.setLayout(dialogWidth, dialogHeight);
    }
}
