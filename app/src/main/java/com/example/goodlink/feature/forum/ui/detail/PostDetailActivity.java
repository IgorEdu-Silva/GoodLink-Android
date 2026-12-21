package com.example.goodlink.feature.forum.ui.detail;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodlink.R;
import com.example.goodlink.core.domain.model.forum.Comment;
import com.example.goodlink.core.domain.model.forum.RepositoryItem;
import com.example.goodlink.core.domain.repository.CommentRepository;
import com.example.goodlink.feature.forum.presentation.CommentActionHandler;
import com.example.goodlink.feature.forum.presentation.CommentPresenter;
import com.example.goodlink.feature.forum.presentation.mapper.CommentUiMapper;
import com.example.goodlink.feature.forum.ui.adapter.AdapterComment;
import com.example.goodlink.feature.forum.ui.model.CommentItemUi;
import com.example.goodlink.feature.forum.ui.popup.PopUpReport;
import com.example.goodlink.infrastructure.firebase.firestore.FireStoreDataManager;
import com.example.goodlink.infrastructure.firebase.forum.FirestoreCommentRepository;
import com.example.goodlink.infrastructure.session.FontSettingsRepositoryImplementation;
import com.example.goodlink.infrastructure.ui.font.FontScaleApplier;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tela da publicação (padrão List-detail do Material 3): o conteúdo completo no topo e os
 * comentários logo abaixo, numa só rolagem, com o campo de comentário fixo embaixo.
 * Substitui o pop-up "Ver mais" e o pop-up de comentários.
 */
public class PostDetailActivity extends AppCompatActivity {

    private static final String TAG = "PostDetailActivity";
    private static final String EXTRA_ID = "repositoryId";
    private static final String EXTRA_AUTHOR = "authorName";
    private static final String EXTRA_CATEGORY = "categoryLabel";
    private static final String EXTRA_SCROLL_TO_COMMENTS = "scrollToComments";

    // A publicação aberta é o mesmo objeto do feed: curtidas e total de comentários feitos aqui
    // já aparecem no card ao voltar.
    private static final Map<String, RepositoryItem> OPEN_ITEMS = new HashMap<>();

    public static void open(@NonNull Context context, @NonNull RepositoryItem item,
                            @NonNull String authorName, @NonNull String categoryLabel,
                            boolean scrollToComments) {
        OPEN_ITEMS.put(item.id(), item);
        Intent intent = new Intent(context, PostDetailActivity.class);
        intent.putExtra(EXTRA_ID, item.id());
        intent.putExtra(EXTRA_AUTHOR, authorName);
        intent.putExtra(EXTRA_CATEGORY, categoryLabel);
        intent.putExtra(EXTRA_SCROLL_TO_COMMENTS, scrollToComments);
        context.startActivity(intent);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(FontScaleApplier.wrap(base, new FontSettingsRepositoryImplementation(base).getFontSize()));
    }

    private RepositoryItem item;
    private String authorName;
    private String categoryLabel;
    private FirebaseUser currentUser;
    private FireStoreDataManager dataManager;
    private CommentPresenter presenter;
    private final CommentUiMapper mapper = new CommentUiMapper();
    private HeaderAdapter headerAdapter;
    private AdapterComment adapterComment;
    private boolean favorited;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);
        // targetSdk 36: o app desenha atrás das barras do sistema; o conteúdo recebe o espaço delas
        // e do teclado, para o campo de comentário fixo embaixo continuar visível ao digitar.
        View root = ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        String id = getIntent().getStringExtra(EXTRA_ID);
        item = id != null ? OPEN_ITEMS.get(id) : null;
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (item == null || currentUser == null) {
            Toast.makeText(this, R.string.usuario_ou_repositorio_invalido, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        authorName = getIntent().getStringExtra(EXTRA_AUTHOR);
        categoryLabel = getIntent().getStringExtra(EXTRA_CATEGORY);
        favorited = item.favoritedByMe();
        dataManager = new FireStoreDataManager();

        Button back = findViewById(R.id.postDetailBack);
        back.setOnClickListener(v -> finish());
        ImageView menu = findViewById(R.id.postDetailMenu);
        menu.setOnClickListener(this::showPostMenu);

        RecyclerView list = findViewById(R.id.postDetailList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        list.setLayoutManager(layoutManager);

        headerAdapter = new HeaderAdapter();
        CommentActionHandler reportHandler = new CommentActionHandler(getSupportFragmentManager());
        adapterComment = new AdapterComment(new AdapterComment.CommentActionListener() {
            @Override public void onLike(@NonNull String commentId) { presenter.toggleLike(commentId); }
            @Override public void onDislike(@NonNull String commentId) { presenter.toggleDislike(commentId); }
            @Override public void onReport(@NonNull String repositoryId) { reportHandler.onReport(repositoryId); }
        });
        list.setAdapter(new ConcatAdapter(headerAdapter, adapterComment));

        CommentRepository repo = new FirestoreCommentRepository(dataManager);
        presenter = new CommentPresenter(dataManager, repo, item.id(), currentUser.getUid(),
                currentUser.getDisplayName(), new CommentPresenter.View() {
                    @Override public void render(@NonNull List<Comment> comments) {
                        List<CommentItemUi> ui = new ArrayList<>(comments.size());
                        for (Comment c : comments) ui.add(mapper.toUi(c, currentUser.getUid()));
                        adapterComment.submitList(ui);
                        item.applyCommentsCount(comments.size());
                        headerAdapter.notifyItemChanged(0);
                    }

                    @Override public void showMessage(int messageRes) {
                        Toast.makeText(PostDetailActivity.this, messageRes, Toast.LENGTH_SHORT).show();
                    }

                    @Override public void onCommentSent() {
                        ((EditText) findViewById(R.id.postDetailCommentInput)).setText("");
                    }

                    @Override public void showError(int messageRes, Object... formatArgs) {
                        String message = getString(messageRes, formatArgs);
                        Toast.makeText(PostDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                        Log.e(TAG, message);
                    }
                });
        presenter.load();

        EditText input = findViewById(R.id.postDetailCommentInput);
        Button send = findViewById(R.id.postDetailCommentSend);
        send.setOnClickListener(v -> presenter.sendComment(input.getText().toString()));

        // Sem conta (anônimo) só lê: o campo de comentário fica desabilitado com a explicação.
        if (currentUser.isAnonymous()) {
            com.google.android.material.textfield.TextInputLayout inputLayout =
                    (com.google.android.material.textfield.TextInputLayout) input.getParent().getParent();
            inputLayout.setHint(getString(R.string.comentar_so_com_conta));
            inputLayout.setEnabled(false);
            send.setEnabled(false);
        }

        // Veio pelo 💬 do card: abre já na seção de comentários (logo após o conteúdo).
        if (getIntent().getBooleanExtra(EXTRA_SCROLL_TO_COMMENTS, false)) {
            list.post(() -> {
                View header = layoutManager.findViewByPosition(0);
                View commentsTitle = header != null ? header.findViewById(R.id.postDetailCommentsTitle) : null;
                int offset = commentsTitle != null ? -((View) commentsTitle.getParent()).getTop() : 0;
                layoutManager.scrollToPositionWithOffset(0, offset);
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isFinishing() && item != null) OPEN_ITEMS.remove(item.id());
    }

    private void openUrl(@NonNull String url) {
        // Só abre links web (http/https); bloqueia intent://, javascript: etc. (SEC-24).
        if (!com.example.goodlink.core.util.WebUrl.isSafe(url)) {
            Toast.makeText(this, R.string.link_invalido, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())));
        } catch (ActivityNotFoundException e) {
            Log.d(TAG, "Não é possível abrir a URL: " + url);
        }
    }

    private void toggleLike() {
        String userId = dataManager.getCurrentUserId();
        if (userId == null) return;
        boolean previousLiked = item.likedByMe();
        long previousCount = item.likesCount();
        item.applyLike(!previousLiked, previousCount + (previousLiked ? -1 : 1));
        headerAdapter.notifyItemChanged(0);

        dataManager.toggleRepositoryLike(item.id(), userId, new FireStoreDataManager.OnRepositoryLikeToggledListener() {
            @Override public void onLikeToggled(boolean likedByMe, long likesCount) {
                item.applyLike(likedByMe, likesCount);
                headerAdapter.notifyItemChanged(0);
            }

            @Override public void onLikeToggleFailed(String errorMessage) {
                item.applyLike(previousLiked, previousCount);
                headerAdapter.notifyItemChanged(0);
                Toast.makeText(PostDetailActivity.this, R.string.erro_ao_curtir, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ⋮ da publicação: as mesmas opções do card (favoritar, copiar link, reportar).
    private void showPostMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_options_items_repository);
        if (favorited) popupMenu.getMenu().findItem(R.id.favority).setTitle(R.string.remover_dos_favoritos);
        popupMenu.getMenu().findItem(R.id.copyLinkRepository).setVisible(!item.embedUrl().trim().isEmpty());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.favority) {
                toggleFavorite();
                return true;
            } else if (id == R.id.copyLinkRepository) {
                String label = getString(R.string.link_do_repositorio);
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                clipboard.setPrimaryClip(ClipData.newPlainText(label, item.embedUrl()));
                Toast.makeText(this, getString(R.string.copiado_para_area_de_transferencia, label), Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.report) {
                PopUpReport.newInstance(item.id()).show(getSupportFragmentManager(), "pop_up_report");
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void toggleFavorite() {
        String userId = dataManager.getCurrentUserId();
        if (userId == null) return;
        if (favorited) {
            dataManager.removeRepositoryFromFavorites(userId, item.id(), new FireStoreDataManager.OnRepositoryRemovedFromFavoritesListener() {
                @Override public void onRepositoryRemovedFromFavorites(String removedRepositoryId) { favorited = false; }
                @Override public void onRepositoryRemoveFromFavoritesFailed(String errorMessage) { Log.e(TAG, errorMessage); }
            });
        } else {
            dataManager.addRepositoryToFavorites(userId, item.id(), new FireStoreDataManager.OnRepositoryAddedToFavoritesListener() {
                @Override public void onRepositoryAddedToFavorites(String addedRepositoryId) { favorited = true; }
                @Override public void onRepositoryAddToFavoritesFailed(String errorMessage) { Log.e(TAG, errorMessage); }
            });
        }
    }

    private void showCommentsSortMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_options_comments);
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.orderByLike) { presenter.sortByLikesDesc(); return true; }
            if (id == R.id.orderByDisLike) { presenter.sortByDislikesDesc(); return true; }
            return false;
        });
        popupMenu.show();
    }

    /** O "card" completo no topo da lista (uma única linha antes dos comentários). */
    private class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_post_detail_header, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            h.category.setText(categoryLabel);
            h.category.setVisibility(categoryLabel == null || categoryLabel.isEmpty() ? View.GONE : View.VISIBLE);
            h.title.setText(item.title());

            StringBuilder meta = new StringBuilder();
            for (String part : new String[]{item.channelName(), authorName, item.publishedAt()}) {
                if (part == null || part.trim().isEmpty()) continue;
                if (meta.length() > 0) meta.append("  ·  ");
                meta.append(part);
            }
            h.meta.setText(meta);

            boolean hasLink = !item.embedUrl().trim().isEmpty();
            h.openLink.setVisibility(hasLink ? View.VISIBLE : View.GONE);
            h.openLink.setOnClickListener(v -> openUrl(item.embedUrl()));

            String description = item.description();
            h.description.setText(description);
            h.description.setVisibility(description.trim().isEmpty() ? View.GONE : View.VISIBLE);

            boolean liked = item.likedByMe();
            int likes = (int) Math.min(Integer.MAX_VALUE, item.likesCount());
            boolean canLike = !currentUser.isAnonymous();
            int color = MaterialColors.getColor(h.like, liked ? androidx.appcompat.R.attr.colorPrimary
                    : com.google.android.material.R.attr.colorOnSurfaceVariant);
            h.like.setText(likes > 0 ? String.valueOf(likes) : "");
            h.like.setIconResource(liked ? R.drawable.ic_thumb_up_rounded_filled : R.drawable.ic_thumb_up_rounded_outline);
            h.like.setIconTint(ColorStateList.valueOf(color));
            h.like.setTextColor(color);
            h.like.setEnabled(canLike);
            h.like.setContentDescription(getString(!canLike ? R.string.curtidas_so_com_conta
                    : liked ? R.string.remover_curtida_publicacao : R.string.curtir_publicacao, likes));
            h.like.setOnClickListener(v -> toggleLike());

            int comments = (int) Math.min(Integer.MAX_VALUE, item.commentsCount());
            h.commentsCount.setText(comments > 0 ? String.valueOf(comments) : "");
            h.commentsTitle.setText(getString(R.string.comentarios_total, comments));
            h.commentsSort.setOnClickListener(PostDetailActivity.this::showCommentsSortMenu);
        }

        @Override
        public int getItemCount() {
            return 1;
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView category, title, meta, description, commentsTitle;
            final MaterialButton openLink, like, commentsCount;
            final ImageView commentsSort;

            Holder(@NonNull View v) {
                super(v);
                category = v.findViewById(R.id.postDetailCategory);
                title = v.findViewById(R.id.postDetailTitle);
                meta = v.findViewById(R.id.postDetailMeta);
                openLink = v.findViewById(R.id.postDetailOpenLink);
                description = v.findViewById(R.id.postDetailDescription);
                like = v.findViewById(R.id.postDetailLike);
                commentsCount = v.findViewById(R.id.postDetailCommentsCount);
                commentsTitle = v.findViewById(R.id.postDetailCommentsTitle);
                commentsSort = v.findViewById(R.id.postDetailCommentsSort);
            }
        }
    }
}
