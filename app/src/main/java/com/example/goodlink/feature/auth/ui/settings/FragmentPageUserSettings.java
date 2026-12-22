package com.example.goodlink.feature.auth.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.goodlink.feature.auth.ui.FragmentPageUserAccount;
import com.example.goodlink.feature.auth.ui.settings.support.FragmentPageUserSupport;
import com.example.goodlink.feature.auth.ui.settings.appearence.FragmentPageUserApparence;
import com.example.goodlink.infrastructure.session.LocalSessionCleaner;
import com.example.goodlink.infrastructure.navigation.HelperNavigateToFragment;
import com.example.goodlink.BuildConfig;
import com.example.goodlink.R;
import com.example.goodlink.infrastructure.notification.HelperNotification;
import com.example.goodlink.infrastructure.session.FeedPreferences;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.NotificationPreferences;
import com.example.goodlink.infrastructure.session.ThemePreferences;
import com.google.android.material.color.MaterialColors;
import com.example.goodlink.feature.forum.ui.login.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FragmentPageUserSettings extends Fragment {
    private ImageView ico_config_feed, ico_config_account, ico_config_security, ico_config_apparence, ico_config_accessibility, ico_config_language, ico_config_notifications, ico_config_support, ico_config_news;
    private TextView text_config_feed, text_config_account, text_config_security, text_config_apparence, text_config_accessibility, text_config_language, text_config_notifications, text_config_support, text_config_news;
    private Button btnLogoutConfig;
    private final Map<Integer, Runnable> actionMap = new HashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_settings, container, false);

        initUI(view);
        setupListener();

        return view;
    }

    private void initUI(View view) {
        btnLogoutConfig = view.findViewById(R.id.btnLogoutConfig);
        ico_config_account = view.findViewById(R.id.ico_config_account);
        text_config_account = view.findViewById(R.id.text_config_account);
        ico_config_security = view.findViewById(R.id.ico_config_security);
        text_config_security = view.findViewById(R.id.text_config_security);
        ico_config_feed = view.findViewById(R.id.ico_config_feed);
        text_config_feed = view.findViewById(R.id.text_config_feed);
        ico_config_apparence = view.findViewById(R.id.ico_config_apparence);
        text_config_apparence = view.findViewById(R.id.text_config_apparence);
        ico_config_accessibility = view.findViewById(R.id.ico_config_accessibility);
        text_config_accessibility = view.findViewById(R.id.text_config_accessibility);
        ico_config_language = view.findViewById(R.id.ico_config_language);
        text_config_language = view.findViewById(R.id.text_config_language);
        ico_config_notifications = view.findViewById(R.id.ico_config_notifications);
        text_config_notifications = view.findViewById(R.id.text_config_notifications);
        ico_config_support = view.findViewById(R.id.ico_config_support);
        text_config_support = view.findViewById(R.id.text_config_support);
        ico_config_news = view.findViewById(R.id.ico_config_news);
        text_config_news = view.findViewById(R.id.text_config_news);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        List<View> viewList = Arrays.asList(ico_config_feed, ico_config_account, ico_config_security, ico_config_apparence, ico_config_accessibility, ico_config_language, ico_config_notifications, ico_config_support, ico_config_news,
                text_config_feed, text_config_account, text_config_security, text_config_apparence, text_config_accessibility, text_config_language, text_config_notifications, text_config_support, text_config_news);
        setViews(viewList, user != null && !user.isAnonymous());
    }

    private final androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks refreshValues =
            new androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks() {
                @Override
                public void onFragmentViewDestroyed(@androidx.annotation.NonNull androidx.fragment.app.FragmentManager fm,
                                                    @androidx.annotation.NonNull Fragment f) {
                    if (f != FragmentPageUserSettings.this && isAdded() && getView() != null) showCurrentValues();
                }

                @Override
                public void onFragmentResumed(@androidx.annotation.NonNull androidx.fragment.app.FragmentManager fm,
                                              @androidx.annotation.NonNull Fragment f) {
                    if (f instanceof FragmentPageUserSettings && f != FragmentPageUserSettings.this
                            && isAdded() && getView() != null) showCurrentValues();
                }
            };

    @Override
    public void onViewCreated(@androidx.annotation.NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requireActivity().getSupportFragmentManager().registerFragmentLifecycleCallbacks(refreshValues, false);
    }

    @Override
    public void onDestroyView() {
        requireActivity().getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(refreshValues);
        super.onDestroyView();
    }

    @Override
    public void onResume() {
        super.onResume();
        showCurrentValues();
    }

    private void showCurrentValues() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) return;
        Context ctx = requireContext();

        setValue(text_config_account, R.string.conta, user.getEmail());

        String sort = FeedPreferences.getDefaultSort(ctx);
        int sortLabel;
        switch (sort) {
            case FeedPreferences.SORT_DATE: sortLabel = R.string.data_de_publica_o; break;
            case FeedPreferences.SORT_ALPHABETICAL: sortLabel = R.string.alfab_tica; break;
            case FeedPreferences.SORT_LIKES: sortLabel = R.string.mais_curtidos; break;
            case FeedPreferences.SORT_COMMENTS: sortLabel = R.string.mais_comentados; break;
            default: sortLabel = R.string.ordenacao_sem; break;
        }
        setValue(text_config_feed, R.string.feed, getString(sortLabel));

        String mode = ThemePreferences.get(ctx);
        String theme = getString(ThemePreferences.LIGHT.equals(mode) ? R.string.tema_claro
                : ThemePreferences.DARK.equals(mode) ? R.string.tema_escuro : R.string.tema_sistema);
        if (!ThemePreferences.LIGHT.equals(mode) && ThemePreferences.getPureBlack(ctx)) {
            theme += " · " + getString(R.string.preto_puro);
        }
        setValue(text_config_apparence, R.string.apar_ncia, theme);

        List<String> access = new java.util.ArrayList<>();
        if (ThemePreferences.getHighContrast(ctx)) access.add(getString(R.string.alto_contraste));
        if (MotionPreferences.isReduced(ctx)) access.add(getString(R.string.reduzir_animacoes));
        setValue(text_config_accessibility, R.string.acessibilidade,
                access.isEmpty() ? getString(R.string.valor_padrao) : android.text.TextUtils.join(" · ", access));

        boolean english = "en".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
        setValue(text_config_language, R.string.linguagem,
                getString(english ? R.string.english_us : R.string.portugu_s_brasil));

        boolean notifOn = NotificationPreferences.getAll(ctx) && HelperNotification.areNotificationsAllowed(ctx);
        setValue(text_config_notifications, R.string.notifica_es,
                getString(notifOn ? R.string.valor_ativadas : R.string.valor_desativadas));

        setValue(text_config_news, R.string.novidades, getString(R.string.versao_x, BuildConfig.VERSION_NAME));
    }

    private void setValue(TextView item, int titleRes, String value) {
        if (item == null) return;
        if (value == null || value.isEmpty()) {
            item.setText(titleRes);
            return;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder(getString(titleRes)).append('\n');
        int start = sb.length();
        sb.append(value);
        sb.setSpan(new RelativeSizeSpan(0.85f), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(MaterialColors.getColor(item,
                com.google.android.material.R.attr.colorOnSurfaceVariant)), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        item.setText(sb);
    }

    private void setupListener() {
        btnLogoutConfig.setOnClickListener(view -> logoutAccount());

        actionMap.put(R.id.ico_config_account, this::openAccountSettings);
        actionMap.put(R.id.text_config_account, this::openAccountSettings);
        actionMap.put(R.id.ico_config_security, this::openSecuritySettings);
        actionMap.put(R.id.text_config_security, this::openSecuritySettings);
        actionMap.put(R.id.ico_config_feed, this::openFeedSettings);
        actionMap.put(R.id.text_config_feed, this::openFeedSettings);
        actionMap.put(R.id.ico_config_apparence, this::openApparenceSettings);
        actionMap.put(R.id.text_config_apparence, this::openApparenceSettings);
        actionMap.put(R.id.ico_config_accessibility, this::openAccessibilitySettings);
        actionMap.put(R.id.text_config_accessibility, this::openAccessibilitySettings);
        actionMap.put(R.id.ico_config_language, this::openLanguageSettings);
        actionMap.put(R.id.text_config_language, this::openLanguageSettings);
        actionMap.put(R.id.ico_config_notifications, this::openNotificationSettings);
        actionMap.put(R.id.text_config_notifications, this::openNotificationSettings);
        actionMap.put(R.id.ico_config_support, this::openSupport);
        actionMap.put(R.id.text_config_support, this::openSupport);
        actionMap.put(R.id.ico_config_news, this::openNews);
        actionMap.put(R.id.text_config_news, this::openNews);

        setClickListeners(v -> {
                    Runnable action = actionMap.get(v.getId());
                    if (action != null) action.run();
                },
                ico_config_account,
                text_config_account,
                ico_config_security,
                text_config_security,
                ico_config_feed,
                text_config_feed,
                ico_config_apparence,
                text_config_apparence,
                ico_config_accessibility,
                text_config_accessibility,
                ico_config_language,
                text_config_language,
                ico_config_notifications,
                text_config_notifications,
                ico_config_support,
                text_config_support,
                ico_config_news,
                text_config_news
        );
    }

    private void setClickListeners(View.OnClickListener listener, View... views) {
        for (View view : views) {
            if (view != null) view.setOnClickListener(listener);
        }
    }

    private void setViews(List<View> views, boolean isEnable)  {
        for (View view : views) {
            if (view != null) {
                view.setEnabled(isEnable);
            }
        }
    }

    private void openAccountSettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserAccount(), "UserAccount", true);
    }

    private void openSecuritySettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserPrivacy(), "UserPrivacy", true);
    }

    private void openFeedSettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserFeed(), "UserFeed", true);
    }

    private void openApparenceSettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserApparence(), "UserApparence", true);
    }

    private void openAccessibilitySettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserAcessibility(), "UserAcessibility", true);
    }

    private void openLanguageSettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserLanguage(), "UserLanguage", true);
    }

    private void openNotificationSettings() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserNotifications(), "UserNotifications", true);
    }

    private void openSupport() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserSupport(), "UserSupport", true);
    }

    private void openNews() {
        HelperNavigateToFragment.navigateTo(requireActivity(), new FragmentPageUserNews(), "UserNews", true);
    }

    private void logoutAccount() {
        android.app.Activity activity = requireActivity();
        FirebaseAuth.getInstance().signOut();
        LocalSessionCleaner.clear(activity).addOnCompleteListener(t -> {
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
        });
    }

    private void viewLogD(String tag, String message){
        Log.d(tag, message);
    }

    private void viewLogE(String tag, String message){
        Log.e(tag, message);
    }

}