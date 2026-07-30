package com.anon.spaceblogserver.modules.article.POJO.VO;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 文章 Feed 流 VO
 * 包含文章基本信息 + 作者 Profile 信息，用于首页文章流展示
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ArticleFeedVO extends Article {

    // ==================== 作者基本信息 ====================

    /** 作者用户名 */
    private String username;

    /** 作者头像 URL */
    private String authorAvatarUrl;

    /** 作者个人简介 */
    private String authorIntro;

    /** 作者文章总数 */
    private Integer authorArticleCount;

    /** 作者获赞总数 */
    private Integer authorStarCount;

    /** 作者收藏总数 */
    private Integer authorLikeCount;
}
