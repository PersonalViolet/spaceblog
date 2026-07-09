package com.anon.common.POJO.DTO;

import lombok.Data;

import java.util.List;

/**
 * 保存文章草稿请求 DTO
 */
@Data
public class ArticleDraftDTO {

    /**
     * 文章标题
     */
    private String title;

    /**
     * 内容格式 blocks / json
     */
    private String contentFormat;

    /**
     * 文章块列表
     */
    private List<ArticleBlockDTO> articleBlocks;

    /**
     * 文章概要
     */
    private String summary;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否发布
     */
    private Boolean isPublished;

    /**
     * 标签群
     */
    private List<String> tags;

    /**
     * 单个内容块 DTO
     */
    @Data
    public static class ArticleBlockDTO {

        /**
         * 顺序索引
         */
        private Integer seq;

        /**
         * 块类型
         */
        private String blockType;

        /**
         * 文本内容
         */
        private String text;

        /**
         * 资产ID（图片等）
         */
        private Long articleAssetId;

        /**
         * UUID生成,用于对应单一文件的表单名称,前端上传的
         */
        private String clientId;
    }
}


