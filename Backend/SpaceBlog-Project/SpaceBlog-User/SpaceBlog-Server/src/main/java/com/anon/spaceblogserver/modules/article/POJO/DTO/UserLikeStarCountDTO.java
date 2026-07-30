package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 按用户聚合文章的点赞数和收藏数（用于更新 x_user_profiles 表的统计字段）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLikeStarCountDTO {
    private Long userId;
    private Long likeCount;
    private Long starCount;
}
