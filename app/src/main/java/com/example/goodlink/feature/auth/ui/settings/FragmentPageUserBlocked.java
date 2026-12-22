package com.example.goodlink.feature.auth.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.goodlink.R;
import com.example.goodlink.infrastructure.firebase.user.BlockedUsers;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class FragmentPageUserBlocked extends Fragment {
    private LinearLayout listContainer;
    private View listCard;
    private TextView emptyText;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_page_user_blocked, container, false);
        listContainer = view.findViewById(R.id.blockedUsersList);
        listCard = view.findViewById(R.id.blockedUsersCard);
        emptyText = view.findViewById(R.id.blockedUsersEmpty);

        view.findViewById(R.id.btnBackBlocked).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        BlockedUsers.ensureLoaded().addOnCompleteListener(t -> {
            if (isAdded()) render();
        });
        return view;
    }

    private void render() {
        listContainer.removeAllViews();
        List<BlockedUsers.Entry> entries = BlockedUsers.list();
        boolean empty = entries.isEmpty();
        emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
        listCard.setVisibility(empty ? View.GONE : View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < entries.size(); i++) {
            BlockedUsers.Entry entry = entries.get(i);
            View row = inflater.inflate(R.layout.item_blocked_user, listContainer, false);
            String name = entry.name.isEmpty() ? getString(R.string.este_usuario) : entry.name;
            ((TextView) row.findViewById(R.id.blockedUserName)).setText(name);
            MaterialButton unblock = row.findViewById(R.id.blockedUserUnblock);
            unblock.setContentDescription(getString(R.string.desbloquear) + " " + name);
            unblock.setOnClickListener(v -> {
                unblock.setEnabled(false);
                BlockedUsers.unblock(entry.uid)
                        .addOnSuccessListener(x -> {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), getString(R.string.usuario_desbloqueado, name),
                                    Toast.LENGTH_SHORT).show();
                            render();
                        })
                        .addOnFailureListener(e -> {
                            if (!isAdded()) return;
                            unblock.setEnabled(true);
                            Toast.makeText(requireContext(), R.string.erro_ao_desbloquear, Toast.LENGTH_SHORT).show();
                        });
            });
            if (i > 0) {
                View divider = inflater.inflate(R.layout.item_blocked_user_divider, listContainer, false);
                listContainer.addView(divider);
            }
            listContainer.addView(row);
        }
    }
}
