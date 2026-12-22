package com.example.goodlink.feature.auth.ui.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.navigation.HelperNavigateToFragment;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.LocalSessionCleaner;
import com.example.goodlink.feature.legal.ui.PolicyActivity;
import com.example.goodlink.feature.legal.ui.TermsAcitivity;
import com.example.goodlink.infrastructure.firebase.user.AccountDataExporter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class FragmentPageUserPrivacy extends Fragment {
    private ImageButton btnBackPrivacy;
    private TextView termsOfService, privacity;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch btnPrivacyToggle;

    private final ActivityResultLauncher<String> saveMyData = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"), this::writeMyData);

    private void writeMyData(@Nullable Uri uri) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (uri == null || user == null || !isAdded()) return;
        Context context = requireContext().getApplicationContext();
        Toast.makeText(context, R.string.preparando_seus_dados, Toast.LENGTH_SHORT).show();
        new AccountDataExporter(FirebaseFirestore.getInstance()).export(user)
                .addOnSuccessListener(json -> {
                    try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
                        if (out == null) throw new java.io.IOException("Sem acesso ao arquivo");
                        out.write(json.getBytes(StandardCharsets.UTF_8));
                        Toast.makeText(context, R.string.dados_salvos, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(context, R.string.erro_ao_baixar_dados, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(context, R.string.erro_ao_baixar_dados, Toast.LENGTH_SHORT).show());
    }

    private void confirmClearCache() {
        Context themed = new android.view.ContextThemeWrapper(requireContext(), R.style.CustomAlertDialog);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(themed)
                .setTitle(R.string.limpar_cache_titulo)
                .setMessage(R.string.limpar_cache_mensagem)
                .setPositiveButton(R.string.limpar, (d, which) -> {
                    Context app = requireContext().getApplicationContext();
                    LocalSessionCleaner.clearCache(app).addOnCompleteListener(t -> {
                        Intent intent = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
                        if (intent == null) return;
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        app.startActivity(intent);
                        Runtime.getRuntime().exit(0);
                    });
                })
                .setNegativeButton(R.string.cancelar, (d, which) -> d.dismiss())
                .create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(R.drawable.border);
        dialog.show();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_privacy, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackPrivacy = view.findViewById(R.id.btnBackPrivacy);
        btnPrivacyToggle = view.findViewById(R.id.btnPrivacyToggle);
        termsOfService = view.findViewById(R.id.termsOfService);
        privacity = view.findViewById(R.id.privacity);

        view.findViewById(R.id.downloadMyDataItem).setOnClickListener(v -> {
            String date = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
            saveMyData.launch("goodlink-meus-dados-" + date + ".json");
        });

        view.findViewById(R.id.clearCacheItem).setOnClickListener(v -> confirmClearCache());

        view.findViewById(R.id.blockedUsersItem).setOnClickListener(v ->
                HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserBlocked(), "UserBlocked", true));

        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        boolean enabled = prefs.getBoolean("crashlytics_enabled", true);
        btnPrivacyToggle.setChecked(enabled);
        crashlytics.setCrashlyticsCollectionEnabled(enabled);
    }

    private void setupListener() {
        btnBackPrivacy.setOnClickListener(v -> {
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

        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());

        btnPrivacyToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            crashlytics.setCrashlyticsCollectionEnabled(isChecked);
            prefs.edit().putBoolean("crashlytics_enabled", isChecked).apply();
            String msg = getString(isChecked ? R.string.crashlytics_habilitado : R.string.crashlytics_desabilitado);
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
        });

        termsOfService.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), TermsAcitivity.class);
            intent.putExtra("fromFragment", true);
            startActivity(intent);
            requireActivity().overridePendingTransition(MotionPreferences.anim(requireContext(), R.anim.scale_in_center), MotionPreferences.anim(requireContext(), R.anim.scale_out_center));
        });

        privacity.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), PolicyActivity.class);
            intent.putExtra("fromFragment", true);
            startActivity(intent);
            requireActivity().overridePendingTransition(MotionPreferences.anim(requireContext(), R.anim.scale_in_center), MotionPreferences.anim(requireContext(), R.anim.scale_out_center));
        });
    }
}
