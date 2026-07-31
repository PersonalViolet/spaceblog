package com.anon.spaceblogserver.modules.article.POJO.VO;

import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ArticleCommentVO extends ArticleComment {

    /**
     * 用户信息
     */
    private UserProfileVO userProfileVO;

    /**
     * 被回复者的用户信息（通过parentId关联获取）
     */
    private UserProfileVO targetUserProfileVO;

    /**
     * 当前用户对该评论的点赞状态：0-未点赞，1-点赞，-1-点踩
     */
    private Integer currentUserVote;
}
