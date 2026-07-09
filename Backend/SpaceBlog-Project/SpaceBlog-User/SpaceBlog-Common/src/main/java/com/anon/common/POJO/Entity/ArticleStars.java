package com.anon.common.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleStars {

    /**
     * 被收藏的文章ID
     */
    private Long articleId;

    /**
     * 收藏用户ID
     */
    private Long userId;

    /**
     * 1=已收藏, 0=已取消
     */
    private Integer status;

    /**
     * 首次收藏时间
     */
    private LocalDateTime createTime;

    /**
     * 状态更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;
}