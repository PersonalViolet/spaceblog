package com.anon.spaceblogserver.modules.article.service.impl;

import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.article.mapper.ArticleCommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentDeletionTest {
    @Mock ArticleCommentMapper mapper;
    @Mock PlatformTransactionManager transactionManager;
    @InjectMocks ArticleServiceImpl service;

    private void existingReply(int status) {
        ArticleComment reply = new ArticleComment();
        reply.setUserId(7L);
        reply.setParentId(2L);
        reply.setStatus(status);
        when(mapper.lockComment(9L, 3L)).thenReturn(reply);
    }

    @Test
    void onlyOwnerCanDelete() {
        existingReply(1);
        assertThrows(ClientException.class, () -> service.deleteComment(8L, 9L, 3L));
        verify(mapper, never()).softDeleteComment(anyLong(), anyLong(), anyLong());
    }

    @Test
    void visibleReplyDecrementsParentOnce() {
        existingReply(1);
        when(mapper.softDeleteComment(9L, 3L, 7L)).thenReturn(1);
        service.deleteComment(7L, 9L, 3L);
        verify(mapper).updateCommentReplyCountById(2L, -1);
    }

    @Test
    void hiddenReplyDoesNotDecrementAgain() {
        existingReply(3);
        when(mapper.softDeleteComment(9L, 3L, 7L)).thenReturn(1);
        service.deleteComment(7L, 9L, 3L);
        verify(mapper, never()).updateCommentReplyCountById(anyLong(), anyInt());
    }

    @Test
    void repeatedDeletionCannotChangeCounts() {
        existingReply(0);
        assertThrows(ClientException.class, () -> service.deleteComment(7L, 9L, 3L));
        verify(mapper, never()).updateCommentReplyCountById(anyLong(), anyInt());
    }
}
