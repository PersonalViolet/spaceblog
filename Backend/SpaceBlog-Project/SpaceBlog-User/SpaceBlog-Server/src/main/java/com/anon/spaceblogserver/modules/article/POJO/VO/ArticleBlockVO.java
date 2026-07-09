package com.anon.spaceblogserver.modules.article.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleBlockVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 顺序索引，从0开始
     */
    private Integer seq;

    /**
     * 块类型
     */
    private String blockType;

    /**
     * 文本内容（段落/富文本）
     */
    private String text;

    /**
     * 文章资产ID（图片块引用）
     */
    private Long articleAssetId;

    /**
     * 创建时间
     */
    private Instant createTime;

    /**
     * 更新时间
     */
    private Instant updateTime;

    /**
     * url
     */
    private String url;


}
