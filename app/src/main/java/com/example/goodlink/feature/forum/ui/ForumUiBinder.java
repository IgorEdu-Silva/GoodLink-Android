package com.example.goodlink.feature.forum.ui;

import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.goodlink.R;
import com.example.goodlink.core.domain.auth.AuthState;
import com.example.goodlink.core.domain.forum.policy.ForumAccessPolicy;
import com.example.goodlink.feature.forum.ui.adapter.AdapterPagerForum;
import com.example.goodlink.feature.forum.ui.adapter.FragmentPageRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public final class ForumUiBinder {

    public interface UiActions {
        void openFormDialog();
    }

    public static final int TAB_HOME = 0;
    public static final int TAB_SETTINGS = 1;

    private final AppCompatActivity activity;
    private final UiActions actions;

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private FloatingActionButton fab;
    private int lastSelectedPage = -1;

    public ForumUiBinder(AppCompatActivity activity, UiActions actions) {
        this.activity = activity;
        this.actions = actions;
    }

    public void bind(AuthState authState) {
        viewPager = activity.findViewById(R.id.repositoriesView);
        tabLayout = activity.findViewById(R.id.tabLayoutInfo);
        fab = activity.findViewById(R.id.floatingBtnPageCentral);

        viewPager.setAdapter(new AdapterPagerForum(activity));

        fab.setEnabled(ForumAccessPolicy.canUseFab(authState));
        viewPager.setUserInputEnabled(ForumAccessPolicy.canSwipePages(authState));

        attachTabs();

        // Segundo toque na aba da casinha (já aberta): volta ao topo do feed.
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {}
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {
                if (tab.getPosition() == TAB_HOME) scrollFeedToTop();
            }
        });

        fab.setOnClickListener(v -> actions.openFormDialog());

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                super.onPageSelected(position);
                handlePageSelected(position, authState);
            }
        });
    }

    private void attachTabs() {
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == TAB_HOME) tab.setIcon(R.drawable.btn_home);
            else if (position == TAB_SETTINGS) tab.setIcon(R.drawable.btn_settings);
        }).attach();
    }

    private void scrollFeedToTop() {
        // O FragmentStateAdapter do ViewPager2 guarda cada página com a tag "f" + posição.
        Fragment page = activity.getSupportFragmentManager().findFragmentByTag("f" + TAB_HOME);
        if (page instanceof FragmentPageRepository) ((FragmentPageRepository) page).scrollToTop();
    }

    private void handlePageSelected(int position, AuthState authState) {
        if (!ForumAccessPolicy.canAccessTab(position, authState)) {
            viewPager.setCurrentItem(TAB_HOME, false);
            Toast.makeText(activity,
                    R.string.aba_desabilitada_anonimo,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        fab.setVisibility(position == TAB_SETTINGS ? View.GONE : View.VISIBLE);

        View container = activity.findViewById(R.id.containerAccount);
        FragmentManager fm = activity.getSupportFragmentManager();

        // Quando a Activity é recriada (ex.: troca de tema na Aparência), o ViewPager2 reenvia a aba atual.
        // Nesse primeiro aviso, se havia uma subpágina aberta (pilha restaurada), ela continua visível,
        // para o "Voltar" do sistema voltar a Configurações em vez de fechar o app.
        boolean firstDispatch = lastSelectedPage == -1;
        lastSelectedPage = position;
        if (firstDispatch && position == TAB_SETTINGS && fm.getBackStackEntryCount() > 0
                && fm.findFragmentById(R.id.containerAccount) != null) {
            if (container != null) {
                container.setVisibility(View.VISIBLE);
                // O aviso que esconde o container ao esvaziar a pilha se perde na recriação; registra de novo.
                fm.addOnBackStackChangedListener(() -> {
                    if (fm.findFragmentById(R.id.containerAccount) == null
                            && container.getVisibility() == View.VISIBLE) {
                        container.setVisibility(View.INVISIBLE);
                    }
                });
            }
            return;
        }

        if (container != null) container.setVisibility(View.INVISIBLE);

        if (fm.getBackStackEntryCount() > 0) {
            fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }
    }
}
