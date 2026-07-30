package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.Data;

/**
 * 文章 Feed 查询参数 DTO
 * 用于首页文章流（最新/推荐）的游标分页查询
 */
@Data
public class ArticleFeedQueryDTO {

    /**
     * Feed 类型：
     * "latest" — 按发布时间倒序（默认）
     * "recommended" — 按推荐评分倒序
     */
    private String feedType = "latest";

    /**
     * 上一页游标：最后一条记录的发布时间（毫秒时间戳）
     * latest 模式用
     */
    private Long lastPublishedAt;

    /**
     * 上一页游标：最后一条记录的推荐评分
     * recommended 模式用
     */
    private Long lastScore;

    /**
     * 上一页游标：最后一条记录的文章 ID
     * 两种模式通用（二级排序）
     */
    private Long lastId;

    /**
     * 每页数量，默认 10
     */
    private Integer limit = 10;
}
