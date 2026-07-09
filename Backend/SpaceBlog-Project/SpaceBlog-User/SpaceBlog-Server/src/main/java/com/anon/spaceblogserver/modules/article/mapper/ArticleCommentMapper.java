package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleCommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

import com.anon.spaceblogserver.modules.article.POJO.DTO.UpdateCommentVoteCountDTO;

@Mapper
public interface ArticleCommentMapper {

    /**
     * 批量更新评论的点赞/点踩数量
     * 用于 syncVote 方法中
     */
    int batchUpdateCommentLikeCountAndDislikeCount(@Param("list") List<UpdateCommentVoteCountDTO> list);

    /**
     * 插入评论
     */
    int insertArticleComment(ArticleComment comment);

    /**
     * 根据ID查询评论
     */
    ArticleComment selectArticleCommentById(@Param("id") Long id);

    /**
     * 查询根级评论（懒加载）
     * @param articleId 文章ID
     * @param lastLike 上一页最后一条的点赞数
     * @param lastCreateTime 上一页最后一条的创建时间
     * @param lastId 上一页最后一条的ID
     * @param limit 每页数量
     * @return 评论列表
     */
    List<ArticleCommentVO> selectRootComments(@Param("articleId") Long articleId,
                                              @Param("lastLike") Integer lastLike,
                                              @Param("lastCreateTime") Instant lastCreateTime,
                                              @Param("lastId") Long lastId,
                                              @Param("limit") Integer limit);

    /**
     * 查询根级评论（按时间排序，懒加载）
     * @param articleId 文章ID
     * @param lastCreateTime 上一页最后一条的创建时间
     * @param lastId 上一页最后一条的ID
     * @param limit 每页数量
     * @return 评论列表
     */
    List<ArticleCommentVO> selectRootCommentsByTime(@Param("articleId") Long articleId,
                                                  @Param("lastCreateTime") Instant lastCreateTime,
                                                  @Param("lastId") Long lastId,
                                                  @Param("limit") Integer limit);

    /**
     * 查询回复（按点赞排序，懒加载）
     * 针对一级和二级，其他级评论统一扁平化为三级评论
     * rootId！= null && parentId == null 代表查找针对二级评论回复(扁平化三级)
     * 不满足上述条件代表查找针对一级评论回复(二级评论)
     */
    List<ArticleCommentVO> selectRepliesByHot(@Param("articleId") Long articleId,
                                            @Param("rootId") Long rootId,
                                            @Param("parentId") Long parentId,
                                            @Param("lastLike") Integer lastLike,
                                            @Param("lastCreateTime") Instant lastCreateTime,
                                            @Param("lastId") Long lastId,
                                            @Param("limit") Integer limit);

    /**
     * 根据评论ID更新回复数量
     * @param id 评论ID
     * @param count 增加的数量
     * @return 更新的行数
     */
    int updateCommentReplyCountById(@Param("id") Long id, @Param("count") Integer count);

    /**
     * 根据评论ID更新点赞数量
     * @param id 评论ID
     * @param count 增加的数量
     * @return 更新的行数
     */
    int updateCommentLikeCountById(@Param("id") Long id, @Param("count") Integer count);

    /**
     * 根据评论ID更新点踩数量
     * @param id 评论ID
     * @param count 增加的数量
     * @return 更新的行数
     */
    int updateCommentDislikeCountById(@Param("id") Long id, @Param("count") Integer count);

    /**
     * 根据评论ID更新评论状态
     * @param id 评论ID
     * @param status 新的状态
     * @return 更新的行数
     */
    int updateCommentStatusById(@Param("id") Long id, @Param("status") Integer status);

}
