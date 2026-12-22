package com.example.goodlink.feature.auth.ui.settings;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.List;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.example.goodlink.BuildConfig;
import com.example.goodlink.R;
import com.example.goodlink.infrastructure.github.GitHubReleases;
import com.example.goodlink.infrastructure.session.MotionPreferences;

public class FragmentPageUserNews extends Fragment {
    ImageButton btnBackNews;
    private View loading;
    private View error;
    private LinearLayout list;
    private View footer;

    private void load() {
        loading.setVisibility(View.VISIBLE);
        error.setVisibility(View.GONE);
        list.removeAllViews();
        footer.setVisibility(View.GONE);
        GitHubReleases.fetch(new GitHubReleases.Callback() {
            @Override
            public void onResult(List<GitHubReleases.Release> releases) {
                if (!isAdded()) return;
                loading.setVisibility(View.GONE);
                if (releases.isEmpty()) {
                    showError(R.string.novidades_vazio);
                    return;
                }
                for (GitHubReleases.Release r : releases) list.addView(card(r));
                footer.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                loading.setVisibility(View.GONE);
                showError(R.string.novidades_erro);
            }
        });
    }

    private void showError(int message) {
        ((TextView) error.findViewById(R.id.newsErrorText)).setText(message);
        error.setVisibility(View.VISIBLE);
    }

    private View card(GitHubReleases.Release r) {
        View v = getLayoutInflater().inflate(R.layout.item_release, list, false);
        ((TextView) v.findViewById(R.id.releaseName)).setText(r.name);
        ((TextView) v.findViewById(R.id.releaseDate)).setText(r.publishedAt == null ? r.tag
                : r.tag + " · " + DateFormat.getDateInstance(DateFormat.LONG,
                        getResources().getConfiguration().getLocales().get(0)).format(r.publishedAt));
        boolean english = "en".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
        String notes = GitHubReleases.notesFor(r, english, r.name);
        TextView notesView = v.findViewById(R.id.releaseNotes);
        notesView.setText(notes);
        notesView.setVisibility(notes.isEmpty() ? View.GONE : View.VISIBLE);
        String installed = BuildConfig.VERSION_NAME;
        if (r.tag.equals(installed) || r.tag.equals("v" + installed)) {
            v.findViewById(R.id.releaseInstalled).setVisibility(View.VISIBLE);
        }
        v.findViewById(R.id.releaseOpen).setOnClickListener(b -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(r.url)));
            } catch (ActivityNotFoundException ignored) {
            }
        });
        return v;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_news, container, false);

        initUi(view);
        setupListener();

        return view;
    }

    private void initUi(View view) {
        btnBackNews = view.findViewById(R.id.btnBackNews);
        loading = view.findViewById(R.id.newsLoading);
        error = view.findViewById(R.id.newsError);
        list = view.findViewById(R.id.newsList);
        footer = view.findViewById(R.id.newsFooter);
        view.findViewById(R.id.newsRetry).setOnClickListener(v -> load());
        load();

    }

    private void setupListener() {
        btnBackNews.setOnClickListener(v -> {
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