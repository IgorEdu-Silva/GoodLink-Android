package com.example.goodlink.feature.auth.ui.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.ContextThemeWrapper;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Switch;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.notification.HelperNotification;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.NotificationPreferences;

public class FragmentPageUserNotifications extends Fragment {
    ImageButton btnBackNotifications;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_notifications, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackNotifications = view.findViewById(R.id.btnBackNotifications);
        bindSwitches(view);

    }

    private Switch allToggle;
    private Switch engagementToggle;
    private Switch pushToggle;
    private View engagementRow;
    private View pushRow;
    private boolean updatingAll;

    private void bindSwitches(View view) {
        allToggle = view.findViewById(R.id.notifAllToggle);
        engagementToggle = view.findViewById(R.id.notifEngagementToggle);
        pushToggle = view.findViewById(R.id.notifPushToggle);
        engagementRow = view.findViewById(R.id.notifEngagementOption);
        pushRow = view.findViewById(R.id.notifPushOption);

        allToggle.setSaveEnabled(false);
        engagementToggle.setSaveEnabled(false);
        pushToggle.setSaveEnabled(false);

        engagementToggle.setChecked(NotificationPreferences.getEngagement(requireContext()));
        pushToggle.setChecked(NotificationPreferences.getPush(requireContext()));
        refreshAll();

        allToggle.setOnCheckedChangeListener((b, checked) -> {
            if (updatingAll) return;
            if (checked && !HelperNotification.areNotificationsAllowed(requireContext())) {
                setAllChecked(false);
                askSystemPermission();
                return;
            }
            NotificationPreferences.setAll(requireContext(), checked);
            setTypesEnabled(checked);
        });
        engagementToggle.setOnCheckedChangeListener((b, checked) ->
                NotificationPreferences.setEngagement(requireContext(), checked));
        pushToggle.setOnCheckedChangeListener((b, checked) ->
                NotificationPreferences.setPush(requireContext(), checked));

        view.findViewById(R.id.notifAllOption).setOnClickListener(v -> allToggle.toggle());
        engagementRow.setOnClickListener(v -> engagementToggle.toggle());
        pushRow.setOnClickListener(v -> pushToggle.toggle());

        view.findViewById(R.id.notificationsAlert).setOnClickListener(v -> openSystemSettings());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (allToggle != null) refreshAll();
    }

    private void refreshAll() {
        boolean on = NotificationPreferences.getAll(requireContext())
                && HelperNotification.areNotificationsAllowed(requireContext());
        setAllChecked(on);
        setTypesEnabled(on);
    }

    private void setAllChecked(boolean on) {
        updatingAll = true;
        allToggle.setChecked(on);
        updatingAll = false;
    }

    private void askSystemPermission() {
        Context themed = new ContextThemeWrapper(requireContext(), R.style.CustomAlertDialog);
        AlertDialog dialog = new AlertDialog.Builder(themed)
                .setTitle(R.string.notif_bloqueadas_titulo)
                .setMessage(R.string.notif_bloqueadas_mensagem)
                .setPositiveButton(R.string.notif_abrir_configuracoes, (d, which) -> {
                    NotificationPreferences.setAll(requireContext(), true);
                    openSystemSettings();
                })
                .setNegativeButton(R.string.cancelar, (d, which) -> d.dismiss())
                .create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(R.drawable.border);
        dialog.show();
    }

    private void openSystemSettings() {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        startActivity(intent);
    }

    private void setTypesEnabled(boolean on) {
        for (View v : new View[]{engagementRow, pushRow}) {
            v.setEnabled(on);
            v.setAlpha(on ? 1f : 0.38f);
        }
        engagementToggle.setEnabled(on);
        pushToggle.setEnabled(on);
    }

    private void setupListener() {
        btnBackNotifications.setOnClickListener(v -> {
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