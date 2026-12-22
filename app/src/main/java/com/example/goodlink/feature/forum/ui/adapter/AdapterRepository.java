package com.example.goodlink.feature.forum.ui.adapter;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodlink.core.domain.model.forum.RepositoryItem;
import com.example.goodlink.infrastructure.firebase.firestore.FireStoreDataManager;
import com.example.goodlink.feature.forum.ui.detail.PostDetailActivity;
import com.example.goodlink.feature.forum.ui.popup.PopUpReport;
import com.example.goodlink.R;
import com.example.goodlink.infrastructure.locale.PortugueseResources;
import com.google.firebase.database.DatabaseReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.goodlink.infrastructure.session.FeedPreferences;
import com.example.goodlink.infrastructure.firebase.user.BlockedUsers;
import com.example.goodlink.feature.forum.ui.popup.BlockUserDialog;

public class AdapterRepository extends RecyclerView.Adapter<AdapterRepository.RepositoryViewHolder> {
    private final List<RepositoryItem> repositories;
    private final AtomicReference<List<RepositoryItem>> repositoriesFull = new AtomicReference<>();
    private final DatabaseReference databaseReference;
    private final Context context;
    private final Map<String, String> userIdToNameMap;
    private OnItemClickListener clickListener;
    private final FireStoreDataManager fireStoreDataManager;
    private boolean compact;
    private Runnable onUserBlocked;

    public void setOnUserBlockedListener(Runnable listener) {
        this.onUserBlocked = listener;
    }

    public AdapterRepository(
            List<RepositoryItem> repositories,
            DatabaseReference databaseReference,
            Context context,
            Map<String, String> userIdToNameMap,
            FireStoreDataManager fireStoreDataManager
    ) {
        this.context = context;
        this.databaseReference = databaseReference;
        this.userIdToNameMap = userIdToNameMap;
        this.fireStoreDataManager = fireStoreDataManager;

        this.repositories = repositories != null
                ? repositories
                : new ArrayList<>();

        this.repositoriesFull.set(new ArrayList<>(this.repositories));
        this.compact = context != null && FeedPreferences.getCompact(context);
    }

    public boolean setCompact(boolean compact) {
        if (this.compact == compact) return false;
        this.compact = compact;
        return true;
    }

    @NonNull
    @Override
    public RepositoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.items_repository_fragment, parent, false);
        return new RepositoryViewHolder(view);
    }

    @SuppressLint({"SetTextI18n", "ClickableViewAccessibility", "NotifyDataSetChanged"})
    @Override
    public void onBindViewHolder(@NonNull RepositoryViewHolder holder, int position) {
        if (position >= 0 && position < repositories.size()) {
            RepositoryItem repository = repositories.get(position);

            if (repository != null) {
                holder.bind(repository);
                holder.tituloTextView.setText(repository.title());
                holder.nomeCanalTextView.setText(repository.channelName());

                String categoria = localizedCategory(repository.category());
                holder.categoriaTextView.setText(categoria);
                holder.categoriaTextView.setVisibility(categoria.isEmpty() ? View.GONE : View.VISIBLE);

                String descricao = repository.description();
                holder.descricaoTextView.setText(descricao != null ? descricao : "");
                holder.descricaoTextView.setMovementMethod(null);
                holder.descricaoTextView.setVisibility(compact ? View.GONE : View.VISIBLE);
                holder.tituloTextView.setMaxLines(compact ? 1 : 2);

                boolean hasChannelUrl = !repository.channelUrl().trim().isEmpty();
                holder.nomeCanalTextView.setTextAppearance(hasChannelUrl ? R.style.GoodLink_Text_CardLink : R.style.GoodLink_Text_CardMeta);
                if (hasChannelUrl) {
                    holder.nomeCanalTextView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (clickListener != null) {
                                clickListener.onItemClick(repository.channelUrl());
                            }
                        }
                    });
                } else {
                    holder.nomeCanalTextView.setOnClickListener(null);
                    holder.nomeCanalTextView.setClickable(false);
                }

                holder.itemView.setOnClickListener(v -> openPostDetail(repository, false));
                holder.tituloTextView.setOnClickListener(v -> openPostDetail(repository, false));

                bindLike(holder, repository);
                holder.likeButton.setOnClickListener(v -> toggleLike(holder, repository));

                holder.comentariosRepositories.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openPostDetail(repository, true);
                    }
                });

                holder.menuIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showPopupMenu(holder.menuIcon, repository);
                    }
                });
            }
        }
    }

    private void bindLike(@NonNull RepositoryViewHolder holder, @NonNull RepositoryItem repository) {
        boolean liked = repository.likedByMe();
        int count = (int) Math.min(Integer.MAX_VALUE, repository.likesCount());
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean canLike = user != null && !user.isAnonymous();

        int color = MaterialColors.getColor(holder.likeButton,
                liked ? androidx.appcompat.R.attr.colorPrimary
                      : com.google.android.material.R.attr.colorOnSurfaceVariant);
        holder.likeButton.setText(count > 0 ? String.valueOf(count) : "");
        holder.likeButton.setIconResource(liked ? R.drawable.ic_thumb_up_rounded_filled : R.drawable.ic_thumb_up_rounded_outline);
        holder.likeButton.setIconTint(ColorStateList.valueOf(color));
        holder.likeButton.setTextColor(color);
        holder.likeButton.setEnabled(canLike);
        holder.likeButton.setContentDescription(context.getString(
                !canLike ? R.string.curtidas_so_com_conta
                        : liked ? R.string.remover_curtida_publicacao : R.string.curtir_publicacao,
                count));

        int comments = (int) Math.min(Integer.MAX_VALUE, repository.commentsCount());
        holder.comentariosRepositories.setText(comments > 0 ? String.valueOf(comments) : "");
        holder.comentariosRepositories.setContentDescription(
                context.getString(R.string.comentarios_publicacao, comments));
    }

    private void toggleLike(@NonNull RepositoryViewHolder holder, @NonNull RepositoryItem repository) {
        String userId = fireStoreDataManager.getCurrentUserId();
        if (userId == null) return;

        boolean previousLiked = repository.likedByMe();
        long previousCount = repository.likesCount();
        repository.applyLike(!previousLiked, previousCount + (previousLiked ? -1 : 1));
        notifyLikeChanged(repository);
        holder.likeButton.setEnabled(false);

        fireStoreDataManager.toggleRepositoryLike(repository.id(), userId,
                new FireStoreDataManager.OnRepositoryLikeToggledListener() {
                    @Override
                    public void onLikeToggled(boolean likedByMe, long likesCount) {
                        repository.applyLike(likedByMe, likesCount);
                        notifyLikeChanged(repository);
                    }

                    @Override
                    public void onLikeToggleFailed(String errorMessage) {
                        repository.applyLike(previousLiked, previousCount);
                        notifyLikeChanged(repository);
                        Toast.makeText(context, R.string.erro_ao_curtir, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void notifyLikeChanged(@NonNull RepositoryItem repository) {
        int index = repositories.indexOf(repository);
        if (index >= 0) notifyItemChanged(index);
    }

    private void showPopupMenu(View view, RepositoryItem repository) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.menu_options_items_repository);

        if (repository.favoritedByMe()) {
            popupMenu.getMenu().findItem(R.id.favority).setTitle(R.string.remover_dos_favoritos);
        }

        popupMenu.getMenu().findItem(R.id.copyLinkRepository).setVisible(!repository.embedUrl().trim().isEmpty());
        popupMenu.getMenu().findItem(R.id.blockUser).setVisible(BlockedUsers.canBlock(repository.authorUserId()));

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.favority) {
                    favorityRepository(repository);
                    return true;
                } else if (itemId == R.id.copyLinkRepository) {
                    copyLinkRepository(repository.id());
                    return true;
                } else if (itemId == R.id.report) {
                    reportRepository(repository.id());
                    return true;
                } else if (itemId == R.id.blockUser) {
                    String name = userIdToNameMap.get(repository.authorUserId());
                    BlockUserDialog.show(context, repository.authorUserId(), name != null ? name : "", () -> {
                        if (onUserBlocked != null) onUserBlocked.run();
                    });
                    return true;
                }
                return false;
            }
        });

        popupMenu.show();
    }

    private void reportRepository(String repositoryId) {
        PopUpReport popUpReport = PopUpReport.newInstance(repositoryId);
        popUpReport.show(((FragmentActivity) context).getSupportFragmentManager(), "pop_up_report");
    }

    private void copyTextToClipboard(String label, String text) {
        copyTextToClipboard(label, text, context.getString(R.string.copiado_para_area_de_transferencia, label));
    }

    private void copyTextToClipboard(String label, String text, String toastMessage) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show();
    }

    private void copyLinkRepository(String repositoryId) {
        FireStoreDataManager fireStoreDataManager = new FireStoreDataManager();
        fireStoreDataManager.getLinksRepositories(repositoryId, new FireStoreDataManager.FireStoreDataListener<RepositoryItem>() {
            @Override
            public void onSuccess(RepositoryItem managerRepository) {
                String linkRepository = managerRepository.embedUrl();
                copyTextToClipboard(context.getString(R.string.link_do_repositorio), linkRepository);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "Error fetching repository details: " + errorMessage);
            }
        });
    }

    private void favorityRepository(RepositoryItem repository) {
        String userId = fireStoreDataManager.getCurrentUserId();
        String repositoryId = repository.id();

        if (userId != null && repositoryId != null) {
            if (repository.favoritedByMe()) {
                fireStoreDataManager.removeRepositoryFromFavorites(userId, repositoryId, new FireStoreDataManager.OnRepositoryRemovedFromFavoritesListener() {
                    @Override
                    public void onRepositoryRemovedFromFavorites(String removedRepositoryId) {
                        Log.d(TAG, "Repositório removida dos favoritos: " + removedRepositoryId);
                        repository.withFavoritedByMe(false);
                        notifyItemChanged(repositories.indexOf(repository));
                    }

                    @Override
                    public void onRepositoryRemoveFromFavoritesFailed(String errorMessage) {
                        Log.e(TAG, "Erro ao remover repository dos favoritos: " + errorMessage);
                    }
                });
            } else {
                fireStoreDataManager.addRepositoryToFavorites(userId, repositoryId, new FireStoreDataManager.OnRepositoryAddedToFavoritesListener() {
                    @Override
                    public void onRepositoryAddedToFavorites(String addedRepositoryId) {
                        Log.d(TAG, "Repositório adicionado aos favoritos: " + addedRepositoryId);
                        repository.withFavoritedByMe(true);
                        notifyItemChanged(repositories.indexOf(repository));
                    }

                    @Override
                    public void onRepositoryAddToFavoritesFailed(String errorMessage) {
                        Log.e(TAG, "Erro ao adicionar repository aos favoritos: " + errorMessage);
                    }
                });
            }
        } else {
            Log.e(TAG, "IDs de usuário ou repositório nulos");
        }
    }

    @NonNull
    private String localizedCategory(String saved) {
        if (saved == null || saved.trim().isEmpty()) return "";
        String[] pt = PortugueseResources.get(context).getStringArray(R.array.categories);
        String[] local = context.getResources().getStringArray(R.array.categories);
        for (int i = 0; i < pt.length && i < local.length; i++) {
            if (saved.equals(pt[i])) return local[i];
        }
        return saved;
    }

    private void openPostDetail(@NonNull RepositoryItem repository, boolean scrollToComments) {
        String name = userIdToNameMap.get(repository.authorUserId());
        PostDetailActivity.open(context, repository,
                name != null ? name : repository.authorUserId(),
                localizedCategory(repository.category()), scrollToComments);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(String url);
    }

    @Override
    public int getItemCount() {
        return repositories.size();
    }

    public class RepositoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView tituloTextView;
        private final TextView descricaoTextView;
        private final TextView categoriaTextView;
        private final TextView nomeCanalTextView;
        private final TextView nomeUsuarioTextView;
        private final TextView dataPubTextView;
        private final MaterialButton comentariosRepositories;
        private final ImageView menuIcon;
        private final MaterialButton likeButton;

        public RepositoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tituloTextView = itemView.findViewById(R.id.titulo_Repository);
            descricaoTextView = itemView.findViewById(R.id.descricao_Repository);
            categoriaTextView = itemView.findViewById(R.id.categoria_Repository);
            nomeCanalTextView = itemView.findViewById(R.id.nomeCanal_Repository);
            nomeUsuarioTextView = itemView.findViewById(R.id.nomeUsuario_Repository);
            dataPubTextView = itemView.findViewById(R.id.dataPub_Repository);
            comentariosRepositories = itemView.findViewById(R.id.commentsRepositories);
            menuIcon = itemView.findViewById(R.id.menuOptionsRepository);
            likeButton = itemView.findViewById(R.id.likeRepository);

        }

        void bind(RepositoryItem r) {
            tituloTextView.setText(r.title());
            descricaoTextView.setText(r.description());
            nomeCanalTextView.setText(r.channelName());

            String name = userIdToNameMap.get(r.authorUserId());
            nomeUsuarioTextView.setText(name != null ? name : r.authorUserId());
            dataPubTextView.setText(r.publishedAt());
        }
    }
}
