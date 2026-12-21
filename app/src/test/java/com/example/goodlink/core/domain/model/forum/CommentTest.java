package com.example.goodlink.core.domain.model.forum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Regras de like/dislike de um comentário (mesmo comportamento que o Firestore aceita: ±1 por vez). */
public class CommentTest {

    private Comment comment(int likes, int dislikes, Reaction mine) {
        return new Comment("c1", "post1", "Ana", "Oi", "21/12/2026", likes, dislikes, mine);
    }

    @Test
    public void curtirSemReacaoSomaUm() {
        Comment c = comment(2, 0, null).toggleReaction(Reaction.LIKE);
        assertEquals(3, c.likesCount());
        assertTrue(c.likedByMe());
    }

    @Test
    public void curtirDeNovoDesfaz() {
        Comment c = comment(3, 0, Reaction.LIKE).toggleReaction(Reaction.LIKE);
        assertEquals(2, c.likesCount());
        assertNull(c.myReaction());
    }

    @Test
    public void trocarDislikePorLikeMoveUmDeCadaLado() {
        Comment c = comment(0, 1, Reaction.DISLIKE).toggleReaction(Reaction.LIKE);
        assertEquals(1, c.likesCount());
        assertEquals(0, c.dislikesCount());
        assertTrue(c.likedByMe());
        assertFalse(c.dislikedByMe());
    }

    @Test
    public void trocarLikePorDislike() {
        Comment c = comment(1, 0, Reaction.LIKE).toggleReaction(Reaction.DISLIKE);
        assertEquals(0, c.likesCount());
        assertEquals(1, c.dislikesCount());
        assertTrue(c.dislikedByMe());
    }

    @Test
    public void contadoresNuncaFicamNegativos() {
        Comment c = new Comment("c1", "p", "Ana", "Oi", null, -5, -1, null);
        assertEquals(0, c.likesCount());
        assertEquals(0, c.dislikesCount());
        assertEquals(0, comment(0, 0, Reaction.LIKE).toggleReaction(Reaction.LIKE).likesCount());
    }
}
