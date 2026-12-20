package com.anon.spaceblogserver.modules.search.service.impl;

import com.alibaba.fastjson.JSON;
import com.anon.spaceblogserver.modules.search.POJO.DTO.ArticleSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchResultVO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchVO;
import com.anon.spaceblogserver.modules.search.config.MeilisearchConfig;
import com.anon.spaceblogserver.modules.search.document.ArticleDocument;
import com.anon.spaceblogserver.modules.search.service.ArticleSearchService;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Index;
import com.meilisearch.sdk.SearchRequest;
import com.meilisearch.sdk.exceptions.MeilisearchException;
import com.meilisearch.sdk.model.TaskInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.anon.spaceblogserver.modules.article.api.ArticleReadApi;

/**
 * 文章搜索服务实现（基于 Meilisearch）
 * <p>
 * 使用 Meilisearch Java SDK 实现文章索引的 CRUD 和全文搜索，
 * 支持高亮、多字段排序、offset/limit 分页。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleSearchServiceImpl implements ArticleSearchService {

    private final Client meilisearchClient;
    private final ArticleReadApi articleReadApi;

    // 索引异步更新，返回前批量排除已隐藏、转私密或已删除的文章。
    private Set<Long> publicIds(com.meilisearch.sdk.model.SearchResult result) {
        List<Long> ids = new ArrayList<>();
        for (Map<String, Object> hit : result.getHits()) {
            ids.add(toLong(hit.get("id")));
        }
        return Set.copyOf(articleReadApi.getPublicIds(ids));
    }

    /**
     * 获取 article 索引实例
     */
    private Index getIndex() {
        return meilisearchClient.index(MeilisearchConfig.ARTICLE_INDEX_NAME);
    }

    // ==================== CRUD 操作 ====================

    /**
     * 新增/更新文章（单条）
     */
    @Override
    public ArticleDocument saveArticle(ArticleDocument article) {
        try {
            String json = JSON.toJSONString(Collections.singletonList(article));
            TaskInfo task = getIndex().addDocuments(json, "id");
            log.debug("文章 [id={}] 写入 Meilisearch，taskUid: {}", article.getId(), task.getTaskUid());
        } catch (MeilisearchException e) {
            log.error("文章 [id={}] 写入 Meilisearch 失败", article.getId(), e);
            throw new RuntimeException("Meilisearch 写入失败", e);
        }
        return article;
    }

    /**
     * 批量新增/更新文章
     */
    @Override
    public List<ArticleDocument> saveBatchArticles(List<ArticleDocument> articles) {
        if (articles == null || articles.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            String json = JSON.toJSONString(articles);
            TaskInfo task = getIndex().addDocuments(json, "id");
            log.info("批量写入 {} 篇文章到 Meilisearch，taskUid: {}", articles.size(), task.getTaskUid());
        } catch (MeilisearchException e) {
            log.error("批量写入 Meilisearch 失败", e);
            throw new RuntimeException("Meilisearch 批量写入失败", e);
        }
        return articles;
    }

    /**
     * 删除文章
     */
    @Override
    public void deleteArticle(Long id) {
        try {
            TaskInfo task = getIndex().deleteDocument(String.valueOf(id));
            log.debug("文章 [id={}] 从 Meilisearch 删除，taskUid: {}", id, task.getTaskUid());
        } catch (MeilisearchException e) {
            log.error("文章 [id={}] 从 Meilisearch 删除失败", id, e);
        }
    }

    // ==================== 搜索操作 ====================

    /**
     * 全文搜索（标题 + 摘要）
     */
    @Override
    public List<ArticleDocument> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }

        SearchRequest request = new SearchRequest(keyword)
                .setLimit(20);

        try {
            com.meilisearch.sdk.model.SearchResult result =
                    (com.meilisearch.sdk.model.SearchResult) getIndex().search(request);

            List<ArticleDocument> list = new ArrayList<>();
            Set<Long> visible = publicIds(result);
            for (Map<String, Object> hit : result.getHits()) {
                if (!visible.contains(toLong(hit.get("id")))) continue;
                list.add(mapToDocument(hit));
            }
            return list;
        } catch (MeilisearchException e) {
            log.error("Meilisearch 搜索失败，keyword: {}", keyword, e);
            return Collections.emptyList();
        }
    }

    /**
     * 高级搜索：关键词 + 作者
     */
    @Override
    public List<ArticleDocument> advancedSearch(String keyword, Long authorId) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }

        SearchRequest request = new SearchRequest(keyword)
                .setFilter(new String[]{"authorId = " + authorId})
                .setLimit(20);

        try {
            com.meilisearch.sdk.model.SearchResult result =
                    (com.meilisearch.sdk.model.SearchResult) getIndex().search(request);

            List<ArticleDocument> list = new ArrayList<>();
            Set<Long> visible = publicIds(result);
            for (Map<String, Object> hit : result.getHits()) {
                if (!visible.contains(toLong(hit.get("id")))) continue;
                list.add(mapToDocument(hit));
            }
            return list;
        } catch (MeilisearchException e) {
            log.error("Meilisearch 高级搜索失败，keyword: {}, authorId: {}", keyword, authorId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 文章搜索（完整版）：关键词高亮 + 多字段排序 + offset/limit 分页
     * <p>
     * 仅返回已发布（status=1）且可见（isShow=1）的文章。
     */
    @Override
    public ArticleSearchResultVO searchArticles(ArticleSearchQueryDTO queryDTO) {
        String keyword = queryDTO.getKeyword();
        // 关键词为空，直接返回空结果
        if (keyword == null || keyword.isBlank()) {
            return new ArticleSearchResultVO(0L, Collections.emptyList(), 0, false);
        }

        int limit = queryDTO.getLimit() != null && queryDTO.getLimit() > 0 ? queryDTO.getLimit() : 10;
        int offset = queryDTO.getOffset() != null ? queryDTO.getOffset() : 0;

        // 1. 构建 SearchRequest
        SearchRequest request = new SearchRequest(keyword)
                .setAttributesToHighlight(new String[]{"title", "summary"})
                .setHighlightPreTag("<em>")
                .setHighlightPostTag("</em>")
                .setFilter(new String[]{"status = 1", "isShow = 1"})
                .setOffset(offset)
                .setLimit(limit);

        // 2. 排序
        String sortBy = queryDTO.getSortBy() != null ? queryDTO.getSortBy() : "relevance";
        switch (sortBy) {
            case "createTime":
                request.setSort(new String[]{"createTime:desc", "id:desc"});
                break;
            case "views":
                request.setSort(new String[]{"views:desc", "id:desc"});
                break;
            case "likes":
                request.setSort(new String[]{"likes:desc", "id:desc"});
                break;
            default:
                // relevance: Meilisearch 默认相关性排序，不设 sort
                break;
        }

        // 按实际扫描条数推进游标。整页都被过滤时继续取下一页。
        List<ArticleSearchVO> records = new ArrayList<>();
        int nextOffset = offset;
        long totalHits;
        boolean hasMore;
        do {
            com.meilisearch.sdk.model.SearchResult result;
            try {
                request.setOffset(nextOffset);
                result = (com.meilisearch.sdk.model.SearchResult) getIndex().search(request);
            } catch (MeilisearchException e) {
                log.error("Meilisearch 搜索失败，keyword: {}", keyword, e);
                return new ArticleSearchResultVO(0L, Collections.emptyList(), offset, false);
            }
            Set<Long> visible = publicIds(result);
            for (Map<String, Object> hit : result.getHits()) {
                if (visible.contains(toLong(hit.get("id")))) {
                    records.add(toSearchVO(hit));
                }
            }
            int scanned = result.getHits().size();
            nextOffset += scanned;
            totalHits = Math.max(0L, result.getEstimatedTotalHits() - (nextOffset - offset - records.size()));
            hasMore = scanned >= limit && nextOffset < result.getEstimatedTotalHits();
        } while (records.isEmpty() && hasMore);

        log.info("Meilisearch 搜索结果 -> keyword={}, total={}, offset={}, nextOffset={}, hasMore={}",
                keyword, totalHits, offset, nextOffset, hasMore);

        return new ArticleSearchResultVO(totalHits, records, nextOffset, hasMore);
    }

    private ArticleSearchVO toSearchVO(Map<String, Object> hit) {
        ArticleSearchVO vo = new ArticleSearchVO();
        vo.setId(toLong(hit.get("id")));
        vo.setTitle((String) hit.get("title"));
        vo.setSummary((String) hit.get("summary"));
        vo.setCoverAssetId(toLong(hit.get("coverAssetId")));
        vo.setCoverAssetUrl((String) hit.get("coverAssetUrl"));
        vo.setLikes(toLong(hit.get("likes")));
        vo.setStars(toLong(hit.get("stars")));
        vo.setViews(toLong(hit.get("views")));
        vo.setAuthorId(toLong(hit.get("authorId")));
        vo.setAuthor((String) hit.get("author"));
        vo.setCreateTime(parseInstant(hit.get("createTime")));
        vo.setPublishedAt(parseInstant(hit.get("publishedAt")));

        // 高亮字段：从 _formatted 中提取，仅当包含 <em> 标签时才赋值
        @SuppressWarnings("unchecked")
        Map<String, Object> formatted = (Map<String, Object>) hit.get("_formatted");
        if (formatted != null) {
            String hlTitle = (String) formatted.get("title");
            if (hlTitle != null && hlTitle.contains("<em>")) {
                vo.setHighlightTitle(hlTitle);
            }
            String hlSummary = (String) formatted.get("summary");
            if (hlSummary != null && hlSummary.contains("<em>")) {
                vo.setHighlightSummary(hlSummary);
            }
        }

        return vo;
    }

    // ==================== 私有工具方法 ====================

    /**
     * Map → ArticleDocument 转换（用于 searchByKeyword / advancedSearch）
     */
    private ArticleDocument mapToDocument(Map<String, Object> hit) {
        ArticleDocument doc = new ArticleDocument();
        doc.setId(toLong(hit.get("id")));
        doc.setTitle((String) hit.get("title"));
        doc.setSummary((String) hit.get("summary"));
        doc.setCoverAssetUrl((String) hit.get("coverAssetUrl"));
        doc.setCoverAssetId(toLong(hit.get("coverAssetId")));
        doc.setLikes(toLong(hit.get("likes")));
        doc.setStars(toLong(hit.get("stars")));
        doc.setViews(toLong(hit.get("views")));
        doc.setIsShow(toInteger(hit.get("isShow")));
        doc.setStatus(toInteger(hit.get("status")));
        doc.setContentFormat((String) hit.get("contentFormat"));
        doc.setPublishedAt(parseInstant(hit.get("publishedAt")));
        doc.setCreateTime(parseInstant(hit.get("createTime")));
        doc.setUpdateTime(parseInstant(hit.get("updateTime")));
        doc.setAuthorId(toLong(hit.get("authorId")));
        doc.setAuthor((String) hit.get("author"));
        return doc;
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Instant parseInstant(Object value) {
        if (value == null) return null;
        if (value instanceof Instant) return (Instant) value;
        try {
            return Instant.parse(value.toString());
        } catch (Exception e) {
            return null;
        }
    }
}
