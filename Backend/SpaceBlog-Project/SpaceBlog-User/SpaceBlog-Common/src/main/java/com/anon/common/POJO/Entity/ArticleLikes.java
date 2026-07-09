package com.anon.common.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleLikes {

    /**
     * 被点赞的文章ID
     */
    private Long articleId;

    /**
     * 点赞用户ID
     */
    private Long userId;

    /**
     * 1=已点赞, 0=已取消
     */
    private Integer status;

    /**
     * 点赞时间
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