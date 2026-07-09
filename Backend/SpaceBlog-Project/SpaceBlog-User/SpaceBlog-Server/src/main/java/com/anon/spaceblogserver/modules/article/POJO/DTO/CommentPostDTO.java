package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.Data;

@Data
public class CommentPostDTO {
    /**
     * 值为null时代表是顶级评论，否则为回复
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 媒体 URL
     */
    private String media;
}
