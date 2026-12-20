package com.anon.spaceblogserver.modules.search.service.impl;

import com.anon.spaceblogserver.modules.article.api.ArticleReadApi;
import com.anon.spaceblogserver.modules.search.POJO.DTO.ArticleSearchQueryDTO;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Index;
import com.meilisearch.sdk.SearchRequest;
import com.meilisearch.sdk.model.SearchResult;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArticleSearchVisibilityTest {
    private SearchResult page(long id) {
        SearchResult page = mock(SearchResult.class);
        ArrayList<HashMap<String, Object>> hits = new ArrayList<>();
        hits.add(new HashMap<>(Map.of("id", id, "title", "article")));
        when(page.getHits()).thenReturn(hits);
        when(page.getEstimatedTotalHits()).thenReturn(2);
        return page;
    }

    @Test
    void skipsStaleIndexPageAndAdvancesPastHiddenHits() throws Exception {
        Client client = mock(Client.class);
        Index index = mock(Index.class);
        ArticleReadApi articles = mock(ArticleReadApi.class);
        when(client.index(anyString())).thenReturn(index);
        SearchResult hidden = page(9L);
        SearchResult visible = page(10L);
        when(index.search(any(SearchRequest.class))).thenReturn(hidden, visible);
        when(articles.getPublicIds(List.of(9L))).thenReturn(List.of());
        when(articles.getPublicIds(List.of(10L))).thenReturn(List.of(10L));

        ArticleSearchQueryDTO query = new ArticleSearchQueryDTO();
        query.setKeyword("article");
        query.setLimit(1);
        var result = new ArticleSearchServiceImpl(client, articles).searchArticles(query);
        var request = ArgumentCaptor.forClass(SearchRequest.class);
        verify(index, times(2)).search(request.capture());
        JSONObject payload = new JSONObject(request.getValue().toString());
        assertEquals("title", payload.getJSONArray("attributesToHighlight").getString(0));
        assertEquals("isShow = 1", payload.getJSONArray("filter").getString(1));
        assertEquals(1L, result.getTotal());
        assertEquals(2, result.getOffset());
        assertFalse(result.getHasMore());
        assertEquals(1, result.getRecords().size());
        assertEquals(10L, result.getRecords().get(0).getId());
    }
}
