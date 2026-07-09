package com.anon.spaceblogserver.modules.article.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleView {
    /**
     * 被浏览的文章ID
     */
    private Long articleId;

    /**
     * 浏览用户ID
     */
    private Long userId;

    /**
     * 浏览时间
     */
    private Instant viewTime;

    /**
     * 访问IP
     */
    private String ip;
}
