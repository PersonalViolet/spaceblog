package com.anon.spaceblogserver.modules.search.service;

import com.anon.spaceblogserver.modules.search.POJO.DTO.ArticleSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchResultVO;
import com.anon.spaceblogserver.modules.search.document.ArticleDocument;

import java.util.List;

public interface ArticleSearchService {
    
    /**
     * 新增/更新文章
     */
    ArticleDocument saveArticle(ArticleDocument article);
    
    /**
     * 批量新增文章
     */
    Iterable<ArticleDocument> saveBatchArticles(List<ArticleDocument> articles);
    
    /**
     * 删除文章
     */
    void deleteArticle(Long id);
    
    /**
     * 全文搜索（标题 + 内容）
     *
     * @param keyword 搜索关键词
     * @return 匹配的文章列表
     */
    List<ArticleDocument> searchByKeyword(String keyword);
    
    /**
     * 高级搜索：关键词 + 作者
     *
     * @param keyword 搜索关键词
     * @param authorId  作者Id（精确匹配）
     * @return 匹配的文章列表
     */
    List<ArticleDocument> advancedSearch(String keyword, Long authorId);

    /**
     * 文章搜索：支持关键词高亮、多种排序、游标分页
     *
     * @param queryDTO 搜索参数
     * @return 搜索结果（含高亮、游标）
     */
    ArticleSearchResultVO searchArticles(ArticleSearchQueryDTO queryDTO);
}
