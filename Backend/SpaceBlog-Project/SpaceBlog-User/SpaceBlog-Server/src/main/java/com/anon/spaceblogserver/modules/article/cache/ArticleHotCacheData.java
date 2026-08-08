package com.anon.spaceblogserver.modules.article.cache;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleBlockVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文章热点缓存数据
 *
 * <p>缓存频繁被访问文章的详情数据，避免每次请求都回源数据库。
 * 根据文章的内容格式填充对应字段：
 * <ul>
 *   <li>{@code BLOCKS} 格式填充 {@code articleBlockVO}</li>
 *   <li>{@code MARKDOWN} 格式填充 {@code contentMd}</li>
 * </ul>
 *
 * <p>注意：{@code isOwner} 与当前请求用户相关，不缓存，读取缓存时按请求动态计算。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleHotCacheData {

    /**
     * 文章元数据
     */
    private Article article;

    /**
     * 标签列表
     */
    private List<TagVO> tagVOs;

    /**
     * 文章块列表（BLOCKS 内容格式使用）
     */
    private List<ArticleBlockVO> articleBlockVO;

    /**
     * Markdown 原始内容（MARKDOWN 内容格式使用）
     */
    private String contentMd;
}
