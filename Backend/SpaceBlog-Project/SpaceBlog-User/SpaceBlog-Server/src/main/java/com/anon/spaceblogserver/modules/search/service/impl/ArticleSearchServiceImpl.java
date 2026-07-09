package com.anon.spaceblogserver.modules.search.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.anon.spaceblogserver.modules.search.POJO.DTO.ArticleSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchResultVO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchVO;
import com.anon.spaceblogserver.modules.search.document.ArticleDocument;
import com.anon.spaceblogserver.modules.search.repository.ArticleRepository;
import com.anon.spaceblogserver.modules.search.service.ArticleSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleSearchServiceImpl implements ArticleSearchService {
    // ES 操作模板（比 Repository 更灵活，支持复杂查询）
    private final ElasticsearchOperations elasticsearchOperations;
    // 基础 Repository
    private final ArticleRepository articleRepository;

    /**
     * 新增/更新文章
     */
    public ArticleDocument saveArticle(ArticleDocument article) {
        return articleRepository.save(article);
    }

    /**
     * 批量新增文章
     */
    public Iterable<ArticleDocument> saveBatchArticles(List<ArticleDocument> articles) {
        return articleRepository.saveAll(articles);
    }

    /**
     * 删除文章
     */
    public void deleteArticle(Long id) {
        articleRepository.deleteById(id);
    }

    /**
     * 全文搜索（标题+内容）
     *
     * @param keyword 搜索关键词
     * @return 匹配的文章列表
     */
    public List<ArticleDocument> searchByKeyword(String keyword) {
        // 构建查询对象
        Query query = NativeQuery.builder().withQuery(QueryBuilders.multiMatch().query(keyword).fields("title", "content").build()._toQuery()).build();
        // 执行搜索
        SearchHits<ArticleDocument> searchHits = elasticsearchOperations.search(query, ArticleDocument.class);
        // 转换为文章列表并返回
        return searchHits.stream()
                .map(hit -> hit.getContent())
                .collect(Collectors.toList());
    }

    /**
     * 高级搜索：关键词 + 作者
     *
     * @param keyword 搜索关键词
     * @param authorId  作者Id（精确匹配）
     * @return 匹配的文章列表
     */
    public List<ArticleDocument> advancedSearch(String keyword, Long authorId) {
        // 构建复合条件：（标题或内容包含关键词）且 作者等于指定值
        // 1. 构建布尔查询
        BoolQuery boolQuery = QueryBuilders.bool()
                .must(QueryBuilders.term(t -> t.field("authorId").value(authorId)))   //作者 ID 精确匹配
                .must(QueryBuilders.multiMatch(m -> m.query(keyword).fields("title", "summary"))).build();  //  关键字模糊匹配 标题、摘要、内容

        // 2. 构建 NativeSearchQuery（原生查询）
        NativeQuery query = NativeQuery.builder().withQuery(boolQuery._toQuery()).build();
        System.out.println(query.getQuery().toString());
        SearchHits<ArticleDocument> searchHits = elasticsearchOperations.search(query, ArticleDocument.class);
        return searchHits.stream()
                .map(hit -> hit.getContent())
                .collect(Collectors.toList());
    }

    /**
     * 文章搜索：支持关键词高亮、多种排序、游标分页
     * 仅返回已发布（status=1）且可见（isShow=1）的文章
     */
    @Override
    public ArticleSearchResultVO searchArticles(ArticleSearchQueryDTO queryDTO) {
        String keyword = queryDTO.getKeyword();
        // 关键词为空，直接返回空结果
        if (keyword == null || keyword.isBlank()) {
            return new ArticleSearchResultVO(0L, Collections.emptyList(), null);
        }

        int limit = queryDTO.getLimit() != null && queryDTO.getLimit() > 0 ? queryDTO.getLimit() : 10;

        // 1. 构建 BoolQuery：关键词匹配 + 状态过滤
        BoolQuery boolQuery = QueryBuilders.bool()
                .must(QueryBuilders.multiMatch(m -> m.query(keyword).fields("title", "summary")))
                .filter(QueryBuilders.term(t -> t.field("status").value(1)))
                .filter(QueryBuilders.term(t -> t.field("isShow").value(1)))
                .build();

        // 2. 构建高亮配置
        HighlightParameters highlightParams = HighlightParameters.builder()
                .withPreTags("<em>")
                .withPostTags("</em>")
                .build();
        List<HighlightField> highlightFields = List.of(
                new HighlightField("title"),
                new HighlightField("summary")
        );
        Highlight highlight = new Highlight(highlightParams, highlightFields);
        HighlightQuery highlightQuery = new HighlightQuery(highlight, ArticleDocument.class);

        // 3. 构建排序
        NativeQueryBuilder queryBuilder = NativeQuery.builder()
                .withQuery(boolQuery._toQuery())
                .withHighlightQuery(highlightQuery)
                .withMaxResults(limit);

        String sortBy = queryDTO.getSortBy() != null ? queryDTO.getSortBy() : "relevance";
        switch (sortBy) {
            case "createTime":
                queryBuilder.withSort(Sort.by(Sort.Order.desc("createTime")));
                queryBuilder.withSort(Sort.by(Sort.Order.desc("id")));
                break;
            case "views":
                queryBuilder.withSort(Sort.by(Sort.Order.desc("views")));
                queryBuilder.withSort(Sort.by(Sort.Order.desc("id")));
                break;
            case "likes":
                queryBuilder.withSort(Sort.by(Sort.Order.desc("likes")));
                queryBuilder.withSort(Sort.by(Sort.Order.desc("id")));
                break;
            default:
                // relevance: 按 _score 降序 + id 降序
                queryBuilder.withSort(Sort.by(Sort.Order.desc("_score")));
                queryBuilder.withSort(Sort.by(Sort.Order.desc("id")));
                break;
        }

        // 4. 游标分页（search_after）
        List<String> searchAfterValues = queryDTO.getSearchAfter();
        if (searchAfterValues != null && !searchAfterValues.isEmpty()) {
            // List<Object> searchAfterObjects = new ArrayList<>(searchAfterValues);
            List<Object> searchAfterObjects = convertSearchAfterTypes(searchAfterValues, sortBy);
            log.info("转换 searchAfter 参数 -> sortBy={}, searchAfterValues={}, searchAfterObjects={}",
                    sortBy, searchAfterValues, searchAfterObjects);
            queryBuilder.withSearchAfter(searchAfterObjects);
        }

        NativeQuery nativeQuery = queryBuilder.build();

        // 5. 执行搜索
        SearchHits<ArticleDocument> searchHits = elasticsearchOperations.search(nativeQuery, ArticleDocument.class);

        // 6. 映射结果
        List<SearchHit<ArticleDocument>> hitList = searchHits.getSearchHits();
        List<ArticleSearchVO> records = hitList.stream().map(hit -> {
            ArticleDocument doc = hit.getContent();
            ArticleSearchVO vo = new ArticleSearchVO();
            vo.setId(doc.getId());
            vo.setTitle(doc.getTitle());
            vo.setSummary(doc.getSummary());
            vo.setCoverAssetId(doc.getCoverAssetId());
            vo.setLikes(doc.getLikes());
            vo.setStars(doc.getStars());
            vo.setViews(doc.getViews());
            vo.setAuthorId(doc.getAuthorId());
            vo.setAuthor(doc.getAuthor());
            vo.setCreateTime(doc.getCreateTime());
            vo.setPublishedAt(doc.getPublishedAt());
            vo.setCoverAssetUrl(doc.getCoverAssetUrl());

            // 高亮字段
            List<String> highlightTitle = hit.getHighlightField("title");
            if (!highlightTitle.isEmpty()) {
                vo.setHighlightTitle(String.join("", highlightTitle));
            }
            List<String> highlightSummary = hit.getHighlightField("summary");
            if (!highlightSummary.isEmpty()) {
                vo.setHighlightSummary(String.join("", highlightSummary));
            }

            return vo;
        }).collect(Collectors.toList());

        // 7. 提取下一页游标
        List<Object> nextSearchAfter = null;
        if (!hitList.isEmpty()) {
            SearchHit<ArticleDocument> lastHit = hitList.get(hitList.size() - 1);
            nextSearchAfter = lastHit.getSortValues();
        }

        long total = searchHits.getTotalHits();
        log.info("返回结果 /api/search/v1/article -> total={}, records={}, nextSearchAfter={}",
                total, records, nextSearchAfter);
        return new ArticleSearchResultVO(total, records, nextSearchAfter);
    }

    /**
     * 根据排序类型转换 searchAfter 的数据类型
     * @param searchAfterValues 前端传来的字符串列表
     * @param sortBy 排序字段
     * @return 转换后的对象列表
     */
    private List<Object> convertSearchAfterTypes(List<String> searchAfterValues, String sortBy) {
        List<Object> result = new ArrayList<>(searchAfterValues.size());

        for (int i = 0; i < searchAfterValues.size(); i++) {
            String value = searchAfterValues.get(i);

            if ("createTime".equals(sortBy) && i == 0) {
                // 第一个字段是 createTime，需要转换为 Instant
                try {
                    // 尝试解析为 ISO-8601 格式
                    result.add(Instant.parse(value));
                } catch (Exception e) {
                    try {
                        // 如果是纯数字，当作毫秒时间戳
                        long timestamp = Long.parseLong(value);
                        result.add(Instant.ofEpochMilli(timestamp));
                    } catch (NumberFormatException ex) {
                        // 都失败，保持原字符串
                        result.add(value);
                    }
                }
            } else if ("views".equals(sortBy) && i == 0) {
                // views 字段是 Integer
                try {
                    result.add(Integer.parseInt(value));
                } catch (NumberFormatException ex) {
                    result.add(value);
                }
            } else if ("likes".equals(sortBy) && i == 0) {
                // likes 字段是 Integer
                try {
                    result.add(Integer.parseInt(value));
                } catch (NumberFormatException ex) {
                    result.add(value);
                }
            } else if ("_score".equals(sortBy) && i == 0) {
                // _score 字段是 Float
                try {
                    result.add(Float.parseFloat(value));
                } catch (NumberFormatException ex) {
                    result.add(value);
                }
            } else if ("id".equals(sortBy) || i >= 1) {
                // id 字段是 Long
                try {
                    result.add(Long.parseLong(value));
                } catch (NumberFormatException ex) {
                    result.add(value);
                }
            } else {
                // 其他情况保持原样
                result.add(value);
            }
        }

        return result;
    }
}
