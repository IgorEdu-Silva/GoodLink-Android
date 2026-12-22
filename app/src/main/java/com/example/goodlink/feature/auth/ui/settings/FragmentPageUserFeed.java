package com.example.goodlink.feature.auth.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Switch;

import androidx.fragment.app.Fragment;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.session.MotionPreferences;
import com.example.goodlink.infrastructure.session.FeedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

@android.annotation.SuppressLint("UseSwitchCompatOrMaterialCode")
public class FragmentPageUserFeed extends Fragment {
    private final Map<Integer, String> sortByRadio = new LinkedHashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_feed, container, false);

        sortByRadio.put(R.id.feedSortNone, FeedPreferences.SORT_NONE);
        sortByRadio.put(R.id.feedSortDate, FeedPreferences.SORT_DATE);
        sortByRadio.put(R.id.feedSortAlphabetical, FeedPreferences.SORT_ALPHABETICAL);
        sortByRadio.put(R.id.feedSortLikes, FeedPreferences.SORT_LIKES);
        sortByRadio.put(R.id.feedSortComments, FeedPreferences.SORT_COMMENTS);

        RadioGroup group = view.findViewById(R.id.feedDefaultSortGroup);
        String current = FeedPreferences.getDefaultSort(requireContext());
        for (Map.Entry<Integer, String> entry : sortByRadio.entrySet()) {
            if (entry.getValue().equals(current)) group.check(entry.getKey());
        }
        group.setOnCheckedChangeListener((g, checkedId) -> {
            String sort = sortByRadio.get(checkedId);
            if (sort != null) FeedPreferences.setDefaultSort(requireContext(), sort);
        });

        Switch compactToggle = view.findViewById(R.id.feedCompactToggle);
        compactToggle.setChecked(FeedPreferences.getCompact(requireContext()));
        compactToggle.setOnCheckedChangeListener((button, checked) ->
                FeedPreferences.setCompact(requireContext(), checked));
        view.findViewById(R.id.feedCompactOption).setOnClickListener(v -> compactToggle.toggle());

        RadioGroup linksGroup = view.findViewById(R.id.feedOpenLinksGroup);
        boolean inApp = FeedPreferences.LINKS_IN_APP.equals(FeedPreferences.getOpenLinks(requireContext()));
        linksGroup.check(inApp ? R.id.feedLinksInApp : R.id.feedLinksInBrowser);
        linksGroup.setOnCheckedChangeListener((g, checkedId) -> FeedPreferences.setOpenLinks(requireContext(),
                checkedId == R.id.feedLinksInApp ? FeedPreferences.LINKS_IN_APP : FeedPreferences.LINKS_IN_BROWSER));

        Switch confirmToggle = view.findViewById(R.id.feedConfirmLinksToggle);
        confirmToggle.setChecked(FeedPreferences.getConfirmLinks(requireContext()));
        confirmToggle.setOnCheckedChangeListener((button, checked) ->
                FeedPreferences.setConfirmLinks(requireContext(), checked));
        view.findViewById(R.id.feedConfirmLinksOption).setOnClickListener(v -> confirmToggle.toggle());

        ImageButton back = view.findViewById(R.id.btnBackFeed);
        back.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(
                            MotionPreferences.anim(requireContext(), R.anim.scale_in_reverse),
                            MotionPreferences.anim(requireContext(), R.anim.scale_out_reverse)
                    )
                    .replace(R.id.containerAccount, new FragmentPageUserSettings(), "UserSettings")
                    .commit();

            View accountContainer = requireActivity().findViewById(R.id.containerAccount);
            accountContainer.postDelayed(() -> accountContainer.setVisibility(View.INVISIBLE), 300);
        });

        return view;
    }
}
