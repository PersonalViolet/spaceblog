package com.anon.spaceblogserver.modules.article.service;

import com.anon.common.POJO.DTO.ArticleDraftDTO;
import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.common.core.domain.PageResult;
import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticleIdsWithUserIdsDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.CommentPostDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.UpdateCommentVoteCountDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleView;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleDetailVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleMarkdownDetailVO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticleFeedQueryDTO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleCursorPageVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleFeedVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.anon.spaceblogserver.modules.article.POJO.VO.CommentListVO;

import com.anon.spaceblogserver.modules.article.POJO.DTO.CommentReplyQueryDTO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ArticleService {

    /**
     * 保存文章或发表文章
     *
     * @param dto 请求体
     */
    void saveArticle(ArticleDraftDTO dto, MultipartHttpServletRequest request);
    
    /**
     * 查询指定用户的文章群
     * @param userId 用户ID
     * @param page 页码（从1开始）
     * @param pageSize 每页大小
     * @param orderBy 排序条件
     * @return 分页文章结果
     */
    PageResult<ArticleWithUsernameVO> getArticlesByUserId(Long userId, Integer page, Integer pageSize, String orderBy);

    ArticleDetailVO getArticleByArticleId(Long userId, Long articleId);

    /**
     * 根据文章ID查询文章作者的用户ID
     * 供消息中心等「已知文章ID、需要作者ID才能拼出详情路由」的场景使用。
     * 非公开文章仅作者本人可查，其余情况返回 403，避免该接口成为未发布文章的作者探测器
     *
     * @param articleId 文章ID
     * @return 文章作者的用户ID
     */
    Long getArticleAuthorId(Long articleId);

    /**
     * 修改指定文章状态
     * @param userId 用户ID
     * @param articleId 文章ID
     * @param status 状态
     */
    void updateArticleStatus(Long userId, Long articleId, Integer status);

    /**
     * 发表评论
     * @param userId 用户ID
     * @param articleId 文章ID
     * @param dto 评论信息
     */
    ArticleComment postComment(Long userId, Long articleId, CommentPostDTO dto);

    void deleteComment(Long userId, Long articleId, Long commentId);

    /**
     * 查询回复（按点赞排序）
     * @param articleId 文章ID
     * @param queryDTO 查询参数
     * @return 评论列表及新游标
     */
    CommentListVO getRepliesByHot(Long articleId, CommentReplyQueryDTO queryDTO);

    /**
     * 批量创建文章浏览记录
     * @param articleIdsWithUserIds 文章ID与用户ID的集合
     * @return 插入的记录数
     */
    int batchCreateArticleViews(List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIds);
    /**
     * 查询根级评论
     * @param articleId 文章ID
     * @param likeCount 游标：点赞数
     * @param createTime 游标：创建时间
     * @param id 游标：评论ID
     * @param limit 限制数量
     * @return 评论列表及新游标
     */
    CommentListVO getRootComments(Long articleId, Integer likeCount, Long createTime, Long id, Integer limit);

    /**
     * 查询根级评论（按时间排序）
     * @param articleId 文章ID
     * @param createTime 游标：创建时间
     * @param id 游标：评论ID
     * @param limit 限制数量
     * @return 评论列表及新游标
     */
    CommentListVO getRootCommentsByTime(Long articleId, Long createTime, Long id, Integer limit);

    /**
     * 批量查询文章浏览记录
     * @param articleIdsWithUserIds 文章ID与用户ID的集合
     * @return 文章浏览记录
     */
    List<ArticleView> getArticleViewsByListofArticleIdsWithUserIds(List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIds);

    /**
     * 批量更新文章浏览量
     * @return 影响行数
     */
    int batchUpdateArticleViews(@Param("articleViewsMap") Map<Long, Long> articleViewsMap);

    void incrementArticleViews(Long articleId);

    void voteComment(Long userId, Long commentId, Integer type);

    /**
     * 同步评论的点赞/拉踩/无状态
     * @return 是否成功
     */
    Boolean syncVote();

    /**
     * 根据评论ID列表聚合查询点赞和点踩数量
     * @param totalcommentId    评论ID集合
     * @return  评论的Id和点赞和点踩数量列表
     */
    List<UpdateCommentVoteCountDTO> getCommentLikeCountAndDislikeCountByListOfCommentId(Set<Long> totalcommentId);

    /**
     * 批量更新评论的点赞数和点踩数
     * @param updateCommentVoteCountDTOList     需要更新的评论点赞数和点踩数列表
     * @param batchSize                   批次大小，建议根据实际情况调整，过大可能导致单次更新过慢，过小可能导致更新次数过多
     * @return      成功更新的记录数
     */
    public int batchUpdateCommentLikeCountAndDislikeCount(List<UpdateCommentVoteCountDTO> updateCommentVoteCountDTOList, Integer batchSize);

    public Integer getUserCommentVoteStatus(Long userId, Long commentId);

    /**
     * 查询需要同步到 ES 的文章
     * @param lastSyncTime 上次同步时间
     * @param failedIds    上次同步失败的文章 ID
     * @return 包含 username 的文章列表
     */
    List<ArticleWithUsernameVO> selectArticlesForEsSync(Instant lastSyncTime, List<Long> failedIds);

    /**
     * 保存 Markdown 格式的文章（v2 接口使用）
     *
     * @param dto        请求体
     * @param coverImage 封面图片（可为 null）
     */
    void saveMarkdownArticle(ArticleMarkdownDraftDTO dto, MultipartFile coverImage);

    /**
     * 获取 Markdown 格式的文章详情（v2 接口使用）
     *
     * @param userId    请求用户 ID（用于权限校验）
     * @param articleId 文章 ID
     * @return Markdown 文章详情 VO
     */
    ArticleMarkdownDetailVO getMarkdownArticleByArticleId(Long userId, Long articleId);

    /**
     * 更新 Markdown 格式的文章（v2 编辑接口使用）
     *
     * @param dto        请求体
     * @param coverImage 封面图片（可为 null，为 null 时不更新封面）
     * @param articleId  文章 ID
     */
    void updateMarkdownArticle(ArticleMarkdownDraftDTO dto, MultipartFile coverImage, Long articleId);

    // ==================== 文章点赞 ====================

    /**
     * 设置文章点赞状态（点赞/取消点赞）
     * @param userId    用户ID
     * @param articleId 文章ID
     * @param isLike    true=点赞, false=取消点赞
     * @return 1=已点赞, 0=已取消
     */
    int toggleArticleLike(Long userId, Long articleId, Boolean isLike);

    /**
     * 获取用户对文章的点赞状态
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return true=已点赞, false=未点赞
     */
    boolean getArticleLikeStatus(Long userId, Long articleId);

    // ==================== 文章收藏 ====================

    /**
     * 设置文章收藏状态（收藏/取消收藏）
     * @param userId    用户ID
     * @param articleId 文章ID
     * @param isStar    true=收藏, false=取消收藏
     * @return 1=已收藏, 0=已取消
     */
    int toggleArticleStar(Long userId, Long articleId, Boolean isStar);

    /**
     * 获取用户对文章的收藏状态
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return true=已收藏, false=未收藏
     */
    boolean getArticleStarStatus(Long userId, Long articleId);

    /**
     * 同步文章点赞和收藏数据（Redis → MySQL）
     * @return 是否成功
     */
    Boolean syncLikeAndStar();

    // ==================== Feed 流 ====================

    /**
     * 获取文章 Feed 流（最新/推荐），使用游标分页
     *
     * @param queryDTO 查询参数（feedType、游标、limit）
     * @return 游标分页结果（包含文章列表和下一页游标）
     */
    ArticleCursorPageVO<ArticleFeedVO> getArticleFeed(ArticleFeedQueryDTO queryDTO);

    void deleteArticle(Long articleId);

    List<Long> getPublicIds(List<Long> ids);
}
