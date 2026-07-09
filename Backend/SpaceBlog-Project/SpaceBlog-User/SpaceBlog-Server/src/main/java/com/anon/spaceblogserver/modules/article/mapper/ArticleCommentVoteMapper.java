package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticleCommentVoteDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.UpdateCommentVoteCountDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleCommentVote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

@Mapper
public interface ArticleCommentVoteMapper {

    /**
     * 批量插入或更新投票记录 (Upsert)
     */
    int batchInsertOrUpdate(@Param("list") List<ArticleCommentVote> list);

    /**
     * 根据用户ID和评论ID列表查询当前投票状态
     */
    List<ArticleCommentVote> selectVotesByUserAndCommentIds(@Param("userId") Long userId, @Param("commentIds") List<Long> commentIds);

    /**
     * 根据DTO列表查询投票记录
     * 用于 syncVote 方法中
     */
    List<ArticleCommentVote> selectArticleCommentsVotesByListOfArticleCommentVoteDTO(@Param("list") List<ArticleCommentVoteDTO> list);

    /**
     * 批量插入投票记录
     * 用于 syncVote 方法中
     */
    int batchInsertArticleCommentsVotes(@Param("list") List<ArticleCommentVoteDTO> list);

    /**
     * 批量更新投票记录
     * 用于 syncVote 方法中
     */
    int batchUpdateArticleCommentsVotes(@Param("list") List<ArticleCommentVoteDTO> list);

    /**
     * 根据评论ID列表查询每个评论的点赞和点踩数量
     * @param commentIds 评论ID集合
     * @return  包含评论ID、点赞数量和点踩数量的DTO列表
     */
    List<UpdateCommentVoteCountDTO> selectCommentLikeCountAndDislikeCountByListOfCommentId(@Param("commentIds") Set<Long> commentIds);

    @Select("SELECT vote FROM x_article_comments_votes WHERE user_id = #{userId} AND comment_id = #{commentId}")
    Integer selectCommentVoteStatusByUserIdAndCommentId(@Param("userId") Long userId, @Param("commentId") Long commentId);
}
