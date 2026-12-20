package com.anon.spaceblogserver.modules.article.service.impl;

import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.cache.ArticleBloomFilterService;
import com.anon.spaceblogserver.modules.article.cache.ArticleCacheService;
import com.anon.spaceblogserver.modules.article.cache.ArticleHotCacheData;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleVisibilityTest {
    @Mock ArticleMapper mapper;
    @Mock UserReadApi users;
    @Mock ArticleCacheService cache;
    @Mock ArticleBloomFilterService bloom;
    @Mock PlatformTransactionManager transactionManager;
    @InjectMocks ArticleServiceImpl service;

    private Article hiddenArticle() {
        Article article = new Article();
        article.setUserCreateBy("7");
        article.setStatus(1);
        article.setIsShow(0);
        when(mapper.selectArticleById(9L)).thenReturn(article);
        return article;
    }

    @Test
    void hiddenArticleIsRejectedBeforeReadingCachedBody() {
        hiddenArticle();
        when(bloom.maybeContains(9L)).thenReturn(true);
        when(users.getCurrentUserId()).thenReturn(null, 8L);
        assertThrows(ClientException.class, () -> service.getMarkdownArticleByArticleId(7L, 9L));
        assertThrows(ClientException.class, () -> service.getMarkdownArticleByArticleId(8L, 9L));
        assertThrows(ClientException.class, () -> service.getArticleAuthorId(9L));
        verifyNoInteractions(cache);
    }

    @Test
    void authorSeesCurrentVisibilityEvenWithOldCacheAndPathCannotGrantOwnership() {
        Article article = hiddenArticle();
        when(bloom.maybeContains(9L)).thenReturn(true);
        when(cache.get(9L)).thenReturn(new ArticleHotCacheData(new Article(), null, null, "body"));
        when(users.getCurrentUserId()).thenReturn(7L);
        var detail = service.getMarkdownArticleByArticleId(7L, 9L);
        assertTrue(detail.getIsOwner());
        assertEquals(0, detail.getArticle().getIsShow());
        article.setIsShow(1);
        when(users.getCurrentUserId()).thenReturn(8L);
        assertFalse(service.getMarkdownArticleByArticleId(8L, 9L).getIsOwner());
    }

    @Test
    void anonymousAndOtherUsersCannotDelete() {
        hiddenArticle();
        when(users.getCurrentUserId()).thenReturn(null, 8L);
        assertThrows(ClientException.class, () -> service.deleteArticle(9L));
        assertThrows(ClientException.class, () -> service.deleteArticle(9L));
        verify(mapper, never()).softDeleteArticle(anyLong(), anyLong());
    }

    @Test
    void authorCanDeleteHiddenArticleOnceAndLosesAccess() {
        hiddenArticle();
        when(users.getCurrentUserId()).thenReturn(7L);
        when(mapper.softDeleteArticle(9L, 7L)).thenReturn(1, 0);
        service.deleteArticle(9L);
        assertThrows(ClientException.class, () -> service.deleteArticle(9L));
        verify(cache).remove(9L);
        when(mapper.selectArticleById(9L)).thenReturn(null);
        when(bloom.maybeContains(9L)).thenReturn(true);
        assertThrows(ClientException.class, () -> service.getMarkdownArticleByArticleId(7L, 9L));
    }
}
