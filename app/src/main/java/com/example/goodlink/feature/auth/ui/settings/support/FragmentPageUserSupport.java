package com.example.goodlink.feature.auth.ui.settings.support;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.example.goodlink.BuildConfig;
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity;
import com.example.goodlink.R;
import com.example.goodlink.feature.legal.ui.PolicyActivity;
import com.example.goodlink.feature.legal.ui.TermsAcitivity;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.feature.auth.ui.settings.FragmentPageUserSettings;

public class FragmentPageUserSupport extends Fragment {
    ImageButton btnBackSupport;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_support, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackSupport = view.findViewById(R.id.btnBackSupport);

        buildFaq(view.findViewById(R.id.faqList));

        view.findViewById(R.id.reportProblemItem).setOnClickListener(v -> openIssue(
                getString(R.string.issue_titulo_problema), getString(R.string.issue_corpo_problema)));
        view.findViewById(R.id.suggestImprovementItem).setOnClickListener(v -> openIssue(
                getString(R.string.issue_titulo_sugestao), getString(R.string.issue_corpo_sugestao)));

        view.findViewById(R.id.sendEmailItem).setOnClickListener(v -> sendEmail());

        view.findViewById(R.id.supportTermsItem).setOnClickListener(v -> openLegal(TermsAcitivity.class));
        view.findViewById(R.id.supportPolicyItem).setOnClickListener(v -> openLegal(PolicyActivity.class));

        ((TextView) view.findViewById(R.id.supportAppVersion)).setText(
                getString(R.string.versao_valor, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        view.findViewById(R.id.copyDeviceInfoItem).setOnClickListener(v -> copyDeviceInfo());
        view.findViewById(R.id.supportLicensesItem).setOnClickListener(v -> {
            OssLicensesMenuActivity.setActivityTitle(getString(R.string.licencas_codigo_aberto));
            startActivity(new Intent(requireContext(), OssLicensesMenuActivity.class));
        });

    }

    private static final String ISSUES_URL = "https://github.com/IgorEdu-Silva/GoodLink-Android/issues/new";

    private static final int[][] FAQ = {
            {R.string.faq_q_publicar, R.string.faq_a_publicar},
            {R.string.faq_q_denunciar, R.string.faq_a_denunciar},
            {R.string.faq_q_excluir, R.string.faq_a_excluir},
            {R.string.faq_q_notificacao, R.string.faq_a_notificacao},
    };

    private void buildFaq(LinearLayout list) {
        LayoutInflater inflater = getLayoutInflater();
        for (int i = 0; i < FAQ.length; i++) {
            if (i > 0) {
                View divider = new View(requireContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.round(getResources().getDisplayMetrics().density));
                int margin = Math.round(16 * getResources().getDisplayMetrics().density);
                lp.setMarginStart(margin);
                lp.setMarginEnd(margin);
                divider.setLayoutParams(lp);
                divider.setBackgroundColor(com.google.android.material.color.MaterialColors.getColor(
                        list, com.google.android.material.R.attr.colorOutlineVariant));
                list.addView(divider);
            }
            View item = inflater.inflate(R.layout.item_faq, list, false);
            TextView question = item.findViewById(R.id.faqQuestion);
            TextView answer = item.findViewById(R.id.faqAnswer);
            ImageView arrow = item.findViewById(R.id.faqArrow);
            question.setText(FAQ[i][0]);
            answer.setText(FAQ[i][1]);
            item.findViewById(R.id.faqHeader).setOnClickListener(v -> {
                boolean open = answer.getVisibility() != View.VISIBLE;
                answer.setVisibility(open ? View.VISIBLE : View.GONE);
                arrow.setRotation(open ? 180f : 0f);
                androidx.core.view.ViewCompat.setStateDescription(v,
                        getString(open ? R.string.faq_aberta : R.string.faq_fechada));
            });
            list.addView(item);
        }
    }

    private String deviceInfo() {
        return "- App: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")\n"
                + "- Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "- " + getString(R.string.issue_aparelho) + ": " + Build.MANUFACTURER + " " + Build.MODEL;
    }

    private void copyDeviceInfo() {
        ClipboardManager clipboard = requireContext().getSystemService(ClipboardManager.class);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.copiar_info_aparelho), deviceInfo()));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(requireContext(), R.string.info_aparelho_copiada, Toast.LENGTH_SHORT).show();
        }
    }

    private void sendEmail() {
        String body = "\n\n\n---\n" + getString(R.string.email_info_aparelho) + "\n" + deviceInfo();
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.email_suporte)})
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_assunto))
                .putExtra(Intent.EXTRA_TEXT, body);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.email_sem_app, Toast.LENGTH_LONG).show();
        }
    }

    private void openIssue(String title, String intro) {
        String body = intro
                + "\n\n---\n"
                + getString(R.string.issue_info_aparelho) + "\n"
                + deviceInfo();
        Uri uri = Uri.parse(ISSUES_URL).buildUpon()
                .appendQueryParameter("title", title)
                .appendQueryParameter("body", body)
                .build();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.issue_sem_navegador, Toast.LENGTH_SHORT).show();
        }
    }

    private void openLegal(Class<?> activity) {
        Intent intent = new Intent(getContext(), activity);
        intent.putExtra("fromFragment", true);
        startActivity(intent);
        requireActivity().overridePendingTransition(
                MotionPreferences.anim(requireContext(), R.anim.scale_in_center),
                MotionPreferences.anim(requireContext(), R.anim.scale_out_center));
    }

    private void setupListener() {
        btnBackSupport.setOnClickListener(v -> {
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