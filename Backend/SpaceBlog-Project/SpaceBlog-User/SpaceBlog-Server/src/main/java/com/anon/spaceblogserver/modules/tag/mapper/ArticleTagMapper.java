package com.anon.spaceblogserver.modules.tag.mapper;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleTagMapper {

    int insertIgnoreRelation(@Param("articleId") Long articleId,
                             @Param("tagId") Long tagId,
                             @Param("displayName") String displayName);

    int updateDisplayName(@Param("articleId") Long articleId,
                          @Param("tagId") Long tagId,
                          @Param("displayName") String displayName);

    /**
     * 批量写入/更新文章标签关系。
     * 使用单条 SQL 完成批量 upsert。
     *
     * @param articleId 文章主键
     * @param relations 键为 tagId，值为 displayName
     * @return 影响行数
     */
    int upsertRelationsBatch(@Param("articleId") Long articleId,
                             @Param("relations") Map<Long, String> relations);

    List<ArticleVO> selectPublishedArticlesByTagAndCreateTime(@Param("slug") String slug,
                                                              @Param("lastCreateTime") Instant lastCreateTime,
                                                              @Param("lastId") Long lastId,
                                                              @Param("limit") Integer limit);

    List<ArticleVO> selectPublishedArticlesByTagAndLikes(@Param("slug") String slug,
                                                       @Param("lastLikes") Long lastLikes,
                                                       @Param("lastId") Long lastId,
                                                       @Param("limit") Integer limit);

    @Select("select tag_id, display_name from x_article_tag where article_id = #{targetId}")
    List<TagVO> selectArticleTagRelationsByArticleId(@Param("targetId") Long targetId);

    /**
     * 删除指定文章的所有标签关联关系（编辑文章时先删后建）。
     * @param articleId 文章 ID
     * @return 删除的关联数量
     */
    int deleteByArticleId(@Param("articleId") Long articleId);
}
