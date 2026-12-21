package com.example.goodlink.infrastructure.firebase.forum.mapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.goodlink.core.domain.model.forum.Comment;
import com.example.goodlink.core.domain.model.forum.Reaction;
import com.example.goodlink.infrastructure.firebase.forum.dto.CommentDocument;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CommentMapperTest {

    /** Regressão: os argumentos chegavam trocados (texto em repositoryId, nome em commentId...). */
    @Test
    public void documentoNovoTemCadaCampoNoLugarCertoEODono() {
        CommentDocument d = CommentMapper.toDocument("c1", "post1", "uid-ana", "Ana", "Muito bom", "21/12/2026");
        assertEquals("c1", d.getCommentId());
        assertEquals("post1", d.getRepositoryId());
        assertEquals("uid-ana", d.getUserId());
        assertEquals("Ana", d.getUserName());
        assertEquals("Muito bom", d.getUserComment());
        assertEquals("21/12/2026", d.getDate());
        assertTrue(d.getLikedBy().isEmpty());
        assertTrue(d.getDislikedBy().isEmpty());
    }

    @Test
    public void reacaoDoUsuarioETotaisVemDasListas() {
        CommentDocument d = CommentMapper.toDocument("c1", "post1", "uid-ana", "Ana", "Oi", null);
        d.setLikedBy(Arrays.asList("eu", "outro"));
        d.setDislikedBy(Collections.singletonList("terceiro"));

        Comment c = CommentMapper.toDomain(d, "eu");
        assertEquals(2, c.likesCount());
        assertEquals(1, c.dislikesCount());
        assertEquals(Reaction.LIKE, c.myReaction());
    }

    @Test
    public void comentarioAntigoSemListasNaoQuebra() {
        CommentDocument d = new CommentDocument();
        Comment c = CommentMapper.toDomain(d, "eu");
        assertEquals(0, c.likesCount());
        assertEquals("", c.text());
    }
}
