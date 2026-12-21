package com.example.goodlink.core.domain.model.forum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Estado de curtidas e total de comentários mostrado no card e na tela da publicação. */
public class RepositoryItemTest {

    private RepositoryItem item() {
        return new RepositoryItem("p1", "Título", "Descrição", "Canal", "https://a.com", "",
                "Matemática", "uid", "21/12/2026", false, 4L, false);
    }

    @Test
    public void aplicarCurtidaAtualizaEstadoETotal() {
        RepositoryItem r = item();
        r.applyLike(true, 5L);
        assertTrue(r.likedByMe());
        assertEquals(5L, r.likesCount());
        r.applyLike(false, 4L);
        assertFalse(r.likedByMe());
        assertEquals(4L, r.likesCount());
    }

    @Test
    public void totalDeComentariosNaoFicaNegativo() {
        RepositoryItem r = item();
        r.applyCommentsCount(3);
        assertEquals(3L, r.commentsCount());
        r.applyCommentsCount(-2);
        assertEquals(0L, r.commentsCount());
    }
}
