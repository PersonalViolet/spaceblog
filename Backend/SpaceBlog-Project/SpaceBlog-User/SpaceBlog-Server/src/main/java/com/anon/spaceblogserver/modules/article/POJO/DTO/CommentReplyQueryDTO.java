package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.Data;

@Data
public class CommentReplyQueryDTO {
    /**
     * 最后一个n+1级评论点赞数量
     */
    private Integer lastLikeCount;

    /**
     * 最后一个n+1级评论创建时对应的时间戳
     */
    private Long lastCreateTime;

    /**
     * 最后一个n+1级评论的id
     */
    private Long lastId;

    /**
     * 默认值5
     */
    private Integer limit;

    /**
     * n级评论的父评论id
     */
    private Long parentId;

    /**
     * n级评论的根评论id
     */
    private Long rootId;

    /**
     * n级评论的id (必传)
     */
    private Long id;
}
