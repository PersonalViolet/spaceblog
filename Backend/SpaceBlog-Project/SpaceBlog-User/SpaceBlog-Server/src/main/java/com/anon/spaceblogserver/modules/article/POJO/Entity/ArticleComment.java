package com.anon.spaceblogserver.modules.article.POJO.Entity;

import com.anon.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;

/**
 * 文章评论实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleComment {

    private Long id;

    /**
     * 关联的文章ID
     */
    private Long articleId;

    /**
     * 父评论ID
     */
    private Long parentId;

    /**
     * 根评论ID
     */
    private Long rootId;

    /**
     * 评论作者ID
     */
    private Long userId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 状态：1=显示,0=用户已删除或历史隐藏,2=待审核,3=管理员禁止展示
     */
    private Integer status;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 点踩数
     */
    private Integer dislikeCount;

    /**
     * 回复数
     */
    private Integer replyCount;

    /**
     * 评论后代数量（包括所有层级的回复）
     */
    private Integer replyDescendantCount;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    private Instant createTime;

    private Instant updateTime;
}
