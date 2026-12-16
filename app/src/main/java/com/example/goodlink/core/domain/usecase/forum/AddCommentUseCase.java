package com.example.goodlink.core.domain.usecase.forum;

import androidx.annotation.NonNull;

import com.example.goodlink.core.domain.repository.CommentRepository;

import java.util.Objects;

public final class AddCommentUseCase {
    /** Código de erro quando o comentário está vazio (a tela converte em texto traduzido). */
    public static final String ERROR_EMPTY_COMMENT = "EMPTY_COMMENT";

    private final CommentRepository repo;

    public AddCommentUseCase(@NonNull CommentRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    public void execute(@NonNull String repositoryId,
                        @NonNull String userName,
                        @NonNull String text,
                        @NonNull CommentRepository.Callback<Void> cb) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            cb.onError(ERROR_EMPTY_COMMENT);
            return;
        }
        repo.addComment(repositoryId, userName, trimmed, cb);
    }
}