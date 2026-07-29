package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.common.POJO.Entity.ArticleStars;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleStarCountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ArticleStarsMapper {

    /**
     * 批量插入或更新收藏记录 (Upsert)
     */
    int batchInsertOrUpdate(@Param("list") List<ArticleStars> list);

    /**
     * 根据文章ID列表查询每个文章的收藏数
     * @param articleIds 文章ID集合
     * @return 包含文章ID和收藏数量的列表
     */
    List<ArticleStarCountVO> selectStarCountByArticleIds(@Param("articleIds") Set<Long> articleIds);

    /**
     * 查询用户对某篇文章的收藏状态
     * @param articleId 文章ID
     * @param userId    用户ID
     * @return true=已收藏, false=未收藏, null=无记录
     */
    Boolean selectStatusByArticleIdAndUserId(@Param("articleId") Long articleId,
                                             @Param("userId") Long userId);

}
