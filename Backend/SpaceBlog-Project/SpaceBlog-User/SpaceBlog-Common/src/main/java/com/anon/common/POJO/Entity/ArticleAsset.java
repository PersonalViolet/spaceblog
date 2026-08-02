package com.anon.common.POJO.Entity;

import com.anon.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 文章资产实体（图片等），对应表 x_article_assets
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ArticleAsset extends BaseEntity {

    /**
     * 上传用户ID
     */
    private Long userId;

    /**
     * 管理端用户ID
     */
    private Long adminUserId;

    /**
     * 资源 URL（公网或 CDN 地址）
     */
    private String url;

    /**
     * 上传者名称
     */
    private String ownerUser;

    /**
     * 当图片没显示出来时的信息
     */
    private String altText;
}


