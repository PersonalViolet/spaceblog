package com.anon.spaceblogserver.modules.article.POJO.VO;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文章 Markdown 详情 VO（v2 接口使用）
 *
 * <p>与 v1 的 {@link ArticleDetailVO} 的区别是用 {@code contentMd} 字符串
 * 替代了 {@code articleBlockVO} 列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleMarkdownDetailVO {

    /**
     * 当前请求用户是否为文章作者
     */
    private Boolean isOwner;

    /**
     * 标签列表
     */
    private List<TagVO> tagVOs;

    /**
     * Markdown 原始内容字符串
     */
    private String contentMd;

    /**
     * 文章元数据
     */
    private Article article;
}
