package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.spaceblogserver.modules.article.POJO.DTO.UpdateArticleLikesAndStarsDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.UserLikeStarCountDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.common.POJO.Entity.ArticleAsset;
import com.anon.common.POJO.Entity.ArticleBlock;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleContent;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleBlockVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleFeedVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface ArticleMapper {

    int insertArticle(Article article);

    int insertArticleAsset(ArticleAsset articleAsset);

    int insertArticleBlocks(List<ArticleBlock> blocks);
    
    /**
     * 查询指定用户的文章
     * @param userId 用户ID
     * @return 文章列表
     */
    List<Article> selectPublicArticlesByUserId(@Param("userId") Long userId);

    List<Article> selectAllArticlesByUserId(@Param("userId") Long userId);

    List<Article> selectDeletedArticlesByUserId(@Param("userId") Long userId);

    List<Article> selectArticlesAndUsernameByUserId(@Param("userId") Long userId);
                                        
    /**
     * 查询指定用户的文章总数
     * @param userId 用户ID
     * @return 文章总数
     */
    int countArticlesByUserId(@Param("userId") Long userId);

    /**
     * 根据ID查询文章
     */
    Article selectArticleById(@Param("id") Long id);

    /**
     * 查询未删除文章的 ID（含草稿和归档）
     * <p>用于启动时全量初始化文章布隆过滤器</p>
     *
     * @return 全部文章 ID 列表
     */
    List<Long> selectAllArticleIds();

    /**
     * 查询文章内容块（包含图片URL）
     */
    List<ArticleBlockVO> selectArticleBlocksWithUrlByArticleId(@Param("articleId") Long articleId);

    /**
     * 更新文章状态
     */
    int updateArticleStatus(@Param("articleId") Long articleId, @Param("status") Integer status);

    @Deprecated
    int batchInsertArticleView(Set<Map.Entry<Long, Long>> articleIdsWithUserIds);

    /**
     * 批量更新文章浏览量
     * @return 影响行数
     */
    int batchUpdateArticleViews(@Param("articleViewsMap") Map<Long, Long> articleViewsMap);

    /**
     * 查询需要同步到 ES 的文章（update_time > lastSyncTime 或 id 在 failedIds 中）
     * @param lastSyncTime 上次同步时间
     * @param failedIds    上次同步失败的文章 ID 列表（可为空）
     * @return 包含 username 的文章列表
     */
    List<ArticleWithUsernameVO> selectArticlesForEsSync(@Param("lastSyncTime") Instant lastSyncTime,
                                                        @Param("failedIds") List<Long> failedIds);

    /**
     * 插入文章 Markdown 内容（v2 接口使用）
     * @param articleContent 文章内容实体
     * @return 影响行数
     */
    int insertArticleContent(ArticleContent articleContent);

    /**
     * 根据文章 ID 查询 Markdown 内容（v2 接口使用）
     * @param articleId 文章 ID
     * @return 文章内容实体，可能为 null
     */
    ArticleContent selectArticleContentByArticleId(@Param("articleId") Long articleId);

    /**
     * 更新文章元数据（v2 编辑接口使用）
     * @param article 文章实体
     * @return 影响行数
     */
    int updateArticle(Article article);

    /**
     * 更新文章 Markdown 内容（v2 编辑接口使用）
     * @param articleContent 文章内容实体
     * @return 影响行数
     */
    int updateArticleContent(ArticleContent articleContent);

    /**
     * 批量更新文章点赞数（增量更新）
     * @param articleLikesMap 文章ID → 点赞增量
     * @return 影响行数
     */
    int batchUpdateArticleLikes(@Param("articleLikesMap") Map<Long, Long> articleLikesMap);

    /**
     * 批量更新文章收藏数（增量更新）
     * @param articleStarsMap 文章ID → 收藏增量
     * @return 影响行数
     */
    int batchUpdateArticleStars(@Param("articleStarsMap") Map<Long, Long> articleStarsMap);

    /**
     * 批量更新文章的点赞数和收藏数（绝对值更新，非增量）
     * @param list DTO 列表，包含 articleId、likes、stars 的最终值
     * @return 影响行数
     */
    int batchUpdateArticleLikesAndStars(@Param("list") List<UpdateArticleLikesAndStarsDTO> list);

    /**
     * 根据受影响的文章 ID 集合，按文章作者（user_create_by）聚合其所有文章的点赞数和收藏数
     * <p>用于同步更新 x_user_profiles 表中的 like_count 和 star_count 统计字段</p>
     * @param articleIds 本次同步涉及的文章 ID 集合
     * @return 按用户聚合的点赞/收藏数列表
     */
    List<UserLikeStarCountDTO> sumLikesAndStarsGroupByUserForArticles(@Param("articleIds") Set<Long> articleIds);

    // ==================== Feed 游标分页 ====================

    /**
     * 游标分页查询已发布文章（按发布时间倒序）
     * 用于首页"最新"Feed 流，JOIN x_user_profiles 获取作者信息
     *
     * @param lastPublishedAt 游标：上页最后一条的发布时间
     * @param lastId          游标：上页最后一条的 ID
     * @param limit           每页数量
     * @return 包含作者信息的文章列表
     */
    List<ArticleFeedVO> selectLatestArticlesCursor(@Param("lastPublishedAt") Instant lastPublishedAt,
                                                    @Param("lastId") Long lastId,
                                                    @Param("limit") Integer limit);

    /**
     * 游标分页查询已发布文章（按推荐评分倒序）
     * 推荐评分公式：likes*2 + stars*3 + views*0.5
     *
     * @param lastScore 游标：上页最后一条的推荐评分
     * @param lastId    游标：上页最后一条的 ID
     * @param limit     每页数量
     * @return 包含作者信息的文章列表
     */
    List<ArticleFeedVO> selectRecommendedArticlesCursor(@Param("lastScore") Long lastScore,
                                                          @Param("lastId") Long lastId,
                                                          @Param("limit") Integer limit);

    int softDeleteArticle(@Param("articleId") Long articleId, @Param("userId") Long userId);

    List<Long> selectPublicIds(@Param("ids") List<Long> ids);
}
