package com.example.goodlink.feature.forum.presentation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.example.goodlink.R;
import com.example.goodlink.core.domain.model.forum.Comment;
import com.example.goodlink.core.domain.model.forum.Reaction;
import com.example.goodlink.core.domain.repository.CommentRepository;
import com.example.goodlink.infrastructure.firebase.firestore.FireStoreDataManager;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;

/** Tela de comentários: carregar, enviar, reagir (com desfazer em caso de erro) e ordenar. */
public class CommentPresenterTest {

    private CommentRepository repo;
    private CommentPresenter.View view;
    private CommentPresenter presenter;

    private final List<Comment> server = Arrays.asList(
            new Comment("c1", "post1", "Ana", "Primeiro", null, 1, 3, null),
            new Comment("c2", "post1", "Bia", "Segundo", null, 5, 0, null));

    @SuppressWarnings("unchecked")
    @Before
    public void setUp() {
        repo = mock(CommentRepository.class);
        view = mock(CommentPresenter.View.class);
        doAnswer(inv -> {
            ((CommentRepository.Callback<List<Comment>>) inv.getArgument(2)).onSuccess(server);
            return null;
        }).when(repo).getByRepositoryId(eq("post1"), eq("eu"), any());
        presenter = new CommentPresenter(mock(FireStoreDataManager.class), repo, "post1", "eu", "Eu", view);
    }

    @SuppressWarnings("unchecked")
    private List<Comment> lastRender(int times) {
        ArgumentCaptor<List<Comment>> captor = ArgumentCaptor.forClass(List.class);
        verify(view, times(times)).render(captor.capture());
        return captor.getValue();
    }

    @Test
    public void carregarMostraOsComentarios() {
        presenter.load();
        assertEquals(2, lastRender(1).size());
    }

    @Test
    public void semNomeDeUsuarioNaoEnvia() {
        CommentPresenter semNome = new CommentPresenter(mock(FireStoreDataManager.class), repo, "post1", "eu", "  ", view);
        semNome.sendComment("Oi");
        verify(view).showError(R.string.nome_do_usuario_indisponivel);
        verify(repo, never()).addComment(anyString(), anyString(), anyString(), any());
    }

    @Test
    public void comentarioVazioMostraErro() {
        presenter.sendComment("   ");
        verify(view).showError(R.string.erro_comentario_vazio);
        verify(view, never()).onCommentSent();
    }

    @SuppressWarnings("unchecked")
    @Test
    public void enviarComSucessoAvisaERecarrega() {
        doAnswer(inv -> {
            ((CommentRepository.Callback<Void>) inv.getArgument(3)).onSuccess(null);
            return null;
        }).when(repo).addComment(eq("post1"), eq("Eu"), eq("Muito bom"), any());

        presenter.sendComment("Muito bom");

        verify(view).onCommentSent();
        verify(view).showMessage(R.string.comentario_enviado);
        verify(repo).getByRepositoryId(eq("post1"), eq("eu"), any());
    }

    @Test
    public void curtirAtualizaNaHora() {
        presenter.load();
        presenter.toggleLike("c1");
        Comment c1 = lastRender(2).get(0);
        assertEquals(2, c1.likesCount());
        assertTrue(c1.likedByMe());
        verify(repo).toggleReaction(eq("c1"), eq("eu"), eq(Reaction.LIKE), any());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void erroAoReagirMostraAvisoERecarregaDoServidor() {
        doAnswer(inv -> {
            ((CommentRepository.Callback<Void>) inv.getArgument(3)).onError("PERMISSION_DENIED");
            return null;
        }).when(repo).toggleReaction(eq("c1"), eq("eu"), eq(Reaction.LIKE), any());

        presenter.load();
        presenter.toggleLike("c1");

        verify(view).showError(R.string.erro_ao_atualizar_reacao, "PERMISSION_DENIED");
        // load inicial + recarga depois do erro
        verify(repo, times(2)).getByRepositoryId(eq("post1"), eq("eu"), any());
        assertEquals(1, lastRender(3).get(0).likesCount());
    }

    @Test
    public void ordenarPorCurtidasEDescurtidas() {
        presenter.load();
        presenter.sortByLikesDesc();
        assertEquals("c2", lastRender(2).get(0).id());
        presenter.sortByDislikesDesc();
        assertEquals("c1", lastRender(3).get(0).id());
    }
}
