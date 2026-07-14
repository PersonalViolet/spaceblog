package com.anon.common.POJO.DTO;

import lombok.Data;

import java.util.List;

/**
 * 文章 Markdown 草稿请求 DTO（v2 接口使用）
 *
 * <p>与 v1 的 {@link ArticleDraftDTO} 相比：
 * <ul>
 *   <li>没有 {@code articleBlocks} 字段 — Markdown 内容替代了块结构</li>
 *   <li>没有 {@code contentFormat} 字段 — v2 接口硬编码为 {@code "markdown"}</li>
 *   <li>新增 {@code contentMd} 字段 — 存放完整的 Markdown 原文</li>
 * </ul>
 */
@Data
public class ArticleMarkdownDraftDTO {

    /**
     * 文章标题
     */
    private String title;

    /**
     * Markdown 格式的完整文章内容
     */
    private String contentMd;

    /**
     * 文章概要
     */
    private String summary;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否发布：{@code true} 立即发布，{@code false} / {@code null} 保存为草稿
     */
    private Boolean isPublished;

    /**
     * 标签名称列表
     */
    private List<String> tags;
}
