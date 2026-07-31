package com.anon.spaceblogserver.modules.article.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentListVO {
    /**
     * 下一页的游标：点赞数
     */
    private Integer likeCount;

    /**
     * 下一页的游标：创建时间
     */
    private Instant createTime;

    /**
     * 下一页的游标：评论ID
     */
    private Long id;

    /**
     * 评论列表
     */
    private List<ArticleCommentVO> comments;

    /**
     * 是否还有更多回复
     */
    private Boolean hasMore;
}
