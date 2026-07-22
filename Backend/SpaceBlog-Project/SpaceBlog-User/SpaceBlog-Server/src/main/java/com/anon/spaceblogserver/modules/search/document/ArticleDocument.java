package com.anon.spaceblogserver.modules.search.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Meilisearch 文章文档（纯 POJO）
 * <p>
 * 通过 fastjson 序列化为 JSON 后存入 Meilisearch，id 字段被指定为 primaryKey。
 * Meilisearch 会自动将 ISO-8601 时间字符串作为可排序字符串处理。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDocument {

    /**
     * 文章 ID（主键，Meilisearch primaryKey）
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 概要
     */
    private String summary;

    /**
     * 封面url
     */
    private String coverAssetUrl;

    /**
     * 封面图引用 assets.id
     */
    private Long coverAssetId;

    /**
     * 点赞数
     */
    private Long likes;

    /**
     * 收藏数
     */
    private Long stars;

    /**
     * 浏览量
     */
    private Long views;

    /**
     * 是否显示：0=否，1=是
     */
    private Integer isShow;

    /**
     * 状态：0=draft,1=published,2=archived
     */
    private Integer status;

    /**
     * 内容格式 blocks / json
     */
    private String contentFormat;

    /**
     * 发表时间（ISO-8601 字符串，Meilisearch 支持字符串排序）
     */
    private Instant publishedAt;

    /**
     * 创建时间
     */
    private Instant createTime;

    /**
     * 更新时间
     */
    private Instant updateTime;

    /**
     * 作者 ID
     */
    private Long authorId;

    /**
     * 作者名
     */
    private String author;
}
