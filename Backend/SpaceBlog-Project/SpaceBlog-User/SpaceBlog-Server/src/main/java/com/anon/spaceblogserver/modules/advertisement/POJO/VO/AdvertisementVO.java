package com.anon.spaceblogserver.modules.advertisement.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 广告视图对象（返回给前端）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdvertisementVO {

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

    /** 广告链接URL */
    private String linkUrl;

    /** 显示在广告上的按钮文字 */
    private String linkText;
}
