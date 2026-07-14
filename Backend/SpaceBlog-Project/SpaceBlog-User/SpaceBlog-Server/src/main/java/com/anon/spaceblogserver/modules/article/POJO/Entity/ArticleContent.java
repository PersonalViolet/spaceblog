package com.anon.spaceblogserver.modules.article.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 文章 Markdown 内容实体，对应 {@code x_article_content} 表。
 *
 * <p>与 {@code x_article} 表是一对一关系，通过 {@code article_id} 关联。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleContent {

    /**
     * 主键
     */
    private Long id;

    /**
     * 关联的文章 ID（对应 x_article.id）
     */
    private Long articleId;

    /**
     * Markdown 原始内容
     */
    private String contentMd;

    /**
     * 创建时间
     */
    private Instant createTime;

    /**
     * 更新时间
     */
    private Instant updateTime;
}
