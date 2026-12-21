package com.example.goodlink.core.domain.usecase.forum;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.goodlink.core.domain.repository.CommentRepository;

import org.junit.Test;

/** Comentário vazio não vai para o servidor; o texto é enviado sem espaços nas pontas. */
public class AddCommentUseCaseTest {

    @SuppressWarnings("unchecked")
    @Test
    public void comentarioVazioERecusadoSemChamarOServidor() {
        CommentRepository repo = mock(CommentRepository.class);
        CommentRepository.Callback<Void> cb = mock(CommentRepository.Callback.class);

        new AddCommentUseCase(repo).execute("post1", "Ana", "   ", cb);

        verify(cb).onError(AddCommentUseCase.ERROR_EMPTY_COMMENT);
        verify(repo, never()).addComment(anyString(), anyString(), anyString(), any());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void textoEnviadoSemEspacosNasPontas() {
        CommentRepository repo = mock(CommentRepository.class);
        CommentRepository.Callback<Void> cb = mock(CommentRepository.Callback.class);

        new AddCommentUseCase(repo).execute("post1", "Ana", "  Muito bom  ", cb);

        verify(repo).addComment(eq("post1"), eq("Ana"), eq("Muito bom"), eq(cb));
    }
}
