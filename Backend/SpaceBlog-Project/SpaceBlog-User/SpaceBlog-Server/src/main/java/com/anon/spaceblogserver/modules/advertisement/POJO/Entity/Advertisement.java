package com.anon.spaceblogserver.modules.advertisement.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 广告实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Advertisement {

    private Long id;

    /** 广告标题 */
    private String title;

    /** 广告内容 */
    private String content;

    /** 广告图片URL */
    private String imageUrl;

    /** 广告位置 */
    private String location;

    private Integer sortOrder;

    /** 广告状态：1=启用，0=禁用 */
    private Integer status;

    /** 广告链接URL */
    private String linkUrl;

    /** 显示在广告上的按钮文字 */
    private String linkText;

    /** 创建人ID -- 后台 */
    private Long adminCreateBy;

    /** 创建人ID -- 用户端 */
    private Long userCreateBy;

    /** 创建时间 */
    private Instant createTime;

    /** 更新人ID -- 后台 */
    private Long adminUpdateBy;

    /** 更新人ID -- 用户端 */
    private Long userUpdateBy;

    /** 更新时间 */
    private Instant updateTime;
}
