package com.example.goodlink.core.domain.model.forum;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class RepositoryItem {

    private final String id;
    private final String title;
    private final String description;
    private final String channelName;
    private final String embedUrl;
    private final String channelUrl;
    private final String category;
    private final String authorUserId;
    private final String publishedAt;
    private final boolean favoritedByMe;
    // Curtidas da publicação. Mudam no lugar (applyLike) para a mesma instância ficar certa
    // tanto na lista exibida quanto na cópia usada pela busca.
    private long likesCount;
    private boolean likedByMe;
    // Total de comentários (contado a partir de userComments ao carregar o feed).
    private long commentsCount;

    public RepositoryItem(
            @NonNull String id,
            @NonNull String title,
            @NonNull String description,
            @NonNull String channelName,
            @NonNull String embedUrl,
            @NonNull String channelUrl,
            @NonNull String category,
            @NonNull String authorUserId,
            @Nullable String publishedAt,
            boolean favoritedByMe
    ) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
        this.channelName = Objects.requireNonNull(channelName);
        this.embedUrl = Objects.requireNonNull(embedUrl);
        this.channelUrl = Objects.requireNonNull(channelUrl);
        this.category = Objects.requireNonNull(category);
        this.authorUserId = Objects.requireNonNull(authorUserId);
        this.publishedAt = publishedAt;
        this.favoritedByMe = favoritedByMe;
    }

    public RepositoryItem(
            @NonNull String id,
            @NonNull String title,
            @NonNull String description,
            @NonNull String channelName,
            @NonNull String embedUrl,
            @NonNull String channelUrl,
            @NonNull String category,
            @NonNull String authorUserId,
            @Nullable String publishedAt,
            boolean favoritedByMe,
            long likesCount,
            boolean likedByMe
    ) {
        this(id, title, description, channelName, embedUrl, channelUrl, category, authorUserId, publishedAt, favoritedByMe);
        this.likesCount = Math.max(0L, likesCount);
        this.likedByMe = likedByMe;
    }

    @NonNull public String id() { return id; }
    @NonNull public String title() { return title; }
    @NonNull public String description() { return description; }
    @NonNull public String channelName() { return channelName; }
    @NonNull public String embedUrl() { return embedUrl; }
    @NonNull public String channelUrl() { return channelUrl; }
    @NonNull public String category() { return category; }
    @NonNull public String authorUserId() { return authorUserId; }
    @Nullable public String publishedAt() { return publishedAt; }

    public boolean favoritedByMe() { return favoritedByMe; }
    public long likesCount() { return likesCount; }
    public boolean likedByMe() { return likedByMe; }

    public long commentsCount() { return commentsCount; }

    public void applyCommentsCount(long commentsCount) {
        this.commentsCount = Math.max(0L, commentsCount);
    }

    public void applyLike(boolean likedByMe, long likesCount) {
        this.likedByMe = likedByMe;
        this.likesCount = Math.max(0L, likesCount);
    }

    public RepositoryItem withFavoritedByMe(boolean v) {
        return new RepositoryItem(id, title, description, channelName, embedUrl, channelUrl, category, authorUserId, publishedAt, v, likesCount, likedByMe);
    }
}