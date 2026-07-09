package com.anon.common.POJO.Entity;

import com.anon.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 文章内容块实体，对应表 x_article_blocks
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ArticleBlock extends BaseEntity {

    /**
     * 所属文章ID
     */
    private Long articleId;

    /**
     * 顺序索引, 从0开始
     */
    private Integer seq;

    /**
     * 块类型 paragraph / heading / image
     */
    private String blockType;

    /**
     * 文本内容
     */
    private String text;

    /**
     * 关联的资产ID（图片等）
     */
    private Long articleAssetId;

    /**
     * UUID生成,用于对应单一文件的表单名称,前端上传的
     */
    private String clientId;
}


