package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.common.POJO.Entity.ArticleLikes;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleLikeCountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ArticleLikesMapper {

    /**
     * 批量插入或更新点赞记录 (Upsert)
     */
    int batchInsertOrUpdate(@Param("list") List<ArticleLikes> list);

    /**
     * 根据文章ID列表查询每个文章的点赞数
     * @param articleIds 文章ID集合
     * @return 包含文章ID和点赞数量的列表
     */
    List<ArticleLikeCountVO> selectLikeCountByArticleIds(@Param("articleIds") Set<Long> articleIds);

    /**
     * 查询用户对某篇文章的点赞状态
     * @param articleId 文章ID
     * @param userId    用户ID
     * @return true=已点赞, false=未点赞, null=无记录
     */
    Boolean selectStatusByArticleIdAndUserId(@Param("articleId") Long articleId,
                                             @Param("userId") Long userId);
}
