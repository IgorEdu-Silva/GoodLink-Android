package com.example.goodlink.feature.forum.presentation.mapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodlink.core.domain.model.forum.Comment;
import com.example.goodlink.core.domain.model.forum.Reaction;
import com.example.goodlink.feature.forum.ui.model.CommentItemUi;

import org.junit.Test;

/** O que a tela de comentários recebe do domínio (texto, autor, contadores e a reação do usuário). */
public class CommentUiMapperTest {

    @Test
    public void copiaOsCamposDoComentarioParaATela() {
        Comment c = new Comment("c1", "post1", "Ana", "Muito bom", "21/12/2026", 3, 1, Reaction.LIKE);

        CommentItemUi ui = new CommentUiMapper().toUi(c, "uid-ana");

        assertEquals("c1", ui.id);
        assertEquals("post1", ui.repositoryId);
        assertEquals("Ana", ui.userName);
        assertEquals("Muito bom", ui.text);
        assertEquals(3, ui.likes);
        assertEquals(1, ui.dislikes);
        assertTrue(ui.likedByMe);
        assertFalse(ui.dislikedByMe);
        assertEquals("21/12/2026", ui.date);
    }

    @Test(expected = NullPointerException.class)
    public void comentarioNuloEhRecusado() {
        new CommentUiMapper().toUi(null, "uid");
    }
}
