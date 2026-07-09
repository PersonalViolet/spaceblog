package com.anon.spaceblogserver.modules.article.POJO.Entity;

import com.anon.common.core.domain.BaseEntity;
import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)  // 添加这一行
public class Article extends BaseEntity {

    /**
     * 标题
     */
    private String title;

    /**
     * 概要
     */
    private String summary;

    /**
     * 封面图引用 assets.id
     */
    private Long coverAssetId;

    /**
     * 封面图引用 assets.url
     */
    private String coverAssetUrl;

    /**
     * 点赞数
     * 收藏数
     * 游览量
     */
    private Long likes;
    private Long stars;
    private Long views;

    /**
     * 是否显示：0=否,1=是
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
     * 备用：存放编辑器导出的 JSON
     */
    private String contentJson;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    /**
     * 发表时间
     */
    private Instant publishedAt;

}



