package com.anon.spaceblogserver.modules.article.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCommentVote {
    private Long commentId;
    private Long userId;
    private Integer vote;
    private Instant createTime;
    private Instant updateTime;
}
