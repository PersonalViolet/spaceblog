package com.anon.spaceblogserver.modules.article.controller.v1;

import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.ArticleDraftDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.common.core.domain.PageResult;
import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticleFeedQueryDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticlesQueryDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.CommentPostDTO;
import com.anon.spaceblogserver.modules.article.POJO.DTO.CommentReplyQueryDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleCursorPageVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleDetailVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleFeedVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;
import com.anon.spaceblogserver.modules.article.POJO.VO.CommentListVO;
import com.anon.spaceblogserver.modules.article.service.ArticleService;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.spaceblogserver.modules.auth.exception.LogoutErrorException;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/**
 * 文章相关接口
 */
@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.ARTICLE + VersionConstant.V1)
public class ArticleController extends BaseController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private UserReadApi userReadApi;

    /**
     * 保存文章草稿（目前仅支持 blocks 格式）
     *
     * @param articleDraftDTO 文章草稿
     * @return 保存结果
     */
//    @PostMapping(value = "/draft", consumes = "multipart/form-data")
//    public AjaxResult saveDraft(@RequestPart("articleDraftDTOJSON") String articleDraftDTO, MultipartHttpServletRequest request) {
//        //前端应在发送请求前更改文件的字段名为对应ClientId属性
//        // 1.校验ClientId 是否全部命中 对应的表单名称 ,若不是,抛出异常； 2.通过MultipartHttpServletRequest类获取文件,想办法将ClientId和文件类型联系起来,因为后续需要封装AssetId回articleBlock ； 3.上传文件到OSS,返回url后插入Article_asset数据库表,填写每个articleBlock的AssetId字段
//        ArticleDraftDTO dto = JSON.parseObject(articleDraftDTO, ArticleDraftDTO.class);
//        log.info("进入请求 /api/article/v1/draft -> {}", dto);
//        articleService.saveArticle(dto, request);
//        return AjaxResult.success();
//    }

    /**
     * 查询指定用户的公开文章群
     */
    @GetMapping(value = "/{userId}")
    public AjaxResult getUserArticles(
            @PathVariable("userId") Long userId,
            ArticlesQueryDTO queryDTO) {

        log.info("进入请求 /api/article/v1/{}/articles -> 查询指定用户的文章群", userId);

        // 参数验证
        if (userId == null) {
            return AjaxResult.error(HttpStatus.BAD_REQUEST, "用户ID不能为空");
        }

        // 构建排序条件
        String orderBy = queryDTO.getSortBy();

        // 调用服务层方法
        PageResult<ArticleWithUsernameVO> pageResult = articleService.getArticlesByUserId(
                userId,
                queryDTO.getPage(),
                queryDTO.getPageSize(),
                orderBy);
        log.info("返回结果 /api/article/v1/{}/articles -> {}", userId, pageResult);
        return AjaxResult.success(pageResult);
    }

    /**
     * 获取指定文章
     */
//    @GetMapping("/{userId}/{articleId}")
//    public AjaxResult getArticle(
//            @PathVariable("userId") Long userId,
//            @PathVariable("articleId") Long articleId
//    ){
//        log.info("进入请求 /api/article/v1/{}/{} -> 获取指定文章", userId, articleId);
//        ArticleDetailVO articleDetailVO = articleService.getArticleByArticleId(userId, articleId);
//        log.info("返回结果 /api/article/v1/{}/{} -> {}", userId, articleId, articleDetailVO);
//        return AjaxResult.success(articleDetailVO);
//    }

    /**
     * 修改指定文章状态
     */
    @PatchMapping("/{userId}/{articleId}/status")
    public AjaxResult updateArticleStatus(
            @PathVariable("userId") Long userId,
            @PathVariable("articleId") Long articleId,
            @RequestBody Integer status
    ){
        log.info("进入请求 /api/article/v1/{}/{}?status={} -> 修改指定文章状态", userId, articleId, status);
        articleService.updateArticleStatus(userId, articleId, status);
        log.info("返回结果 /api/article/v1/{}/{}?status={} -> OK", userId, articleId, status);
        return AjaxResult.success("ojbk");
    }

    /**
     * 文章游览量增加
     * @param articleId 文章ID
     * @return  AjaxResult.success()
     */
    @PostMapping("/{articleId}/views")
    public AjaxResult incrementArticleViews(
            @PathVariable("articleId") Long articleId
    ) {
        log.info("进入请求 /api/article/v1/{}/views -> 增加文章浏览量", articleId);
        articleService.incrementArticleViews(articleId);
        return AjaxResult.success();
    }

    /**
     * 根据文章ID查询文章作者的用户ID
     * 供消息中心等「已知文章ID、需要作者ID才能拼出详情路由」的场景使用
     * @param articleId 文章ID
     * @return 文章作者的用户ID
     */
    @GetMapping("/{articleId}/author")
    public AjaxResult getArticleAuthor(
            @PathVariable("articleId") Long articleId
    ) {
        log.info("进入请求 /api/article/v1/{}/author -> 查询文章作者ID", articleId);
        Long authorId = articleService.getArticleAuthorId(articleId);
        log.info("返回结果 /api/article/v1/{}/author -> authorId={}", articleId, authorId);
        return AjaxResult.success(authorId);
    }

    /**
     * 发表评论
     */
    @PostMapping("/{articleId}/comments")
    public AjaxResult postComment(
            @PathVariable("articleId") Long articleId,
            @RequestBody CommentPostDTO dto
    ) {
        log.info("进入请求 /api/article/v1/{}/comments -> 发表评论 {}", articleId, dto);
        
        // 获取当前用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof MyUserDetails)) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户认证信息异常");
        }
        MyUserDetails userDetails = (MyUserDetails) principal;
        Long userId = userDetails.getUser().getId();

        ArticleComment articleCommentVO = articleService.postComment(userId, articleId, dto);

        log.info("返回结果 /api/article/v1/{}/comments ", articleId);
        return AjaxResult.success(articleCommentVO);
    }

    /**
     * 查看根级评论(按点赞排序)
     */
    @GetMapping("/{articleId}/comments/")
    public AjaxResult getRootComments(
            @PathVariable("articleId") Long articleId,
            @RequestParam(value = "likeCount", required = false) Integer likeCount,
            @RequestParam(value = "createTime", required = false) Long createTime,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "limit", required = false, defaultValue = "5") Integer limit
    ) {
        log.info("进入请求 /api/article/v1/{}/comments/ -> 查看根级评论 likeCount={}, createTime={}, id={}, limit={}",
                articleId, likeCount, createTime, id, limit);

        CommentListVO result = articleService.getRootComments(articleId, likeCount, createTime, id, limit);

        log.info("返回结果 /api/article/v1/{}/comments/ -> size={}", articleId,
                result.getComments() != null ? result.getComments().size() : 0);
        return AjaxResult.success(result);
    }

    /**
     * 查看根级评论(按时间排序)
     */
    @GetMapping("/{articleId}/comments/createTimeDesc")
    public AjaxResult getRootCommentsByTime(
            @PathVariable("articleId") Long articleId,
            @RequestParam(value = "createTime", required = false) Long createTime,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "limit", required = false, defaultValue = "5") Integer limit
    ) {
        log.info("进入请求 /api/article/v1/{}/comments/createTimeDesc -> 查看根级评论 createTime={}, id={}, limit={}",
                articleId, createTime, id, limit);

        CommentListVO result = articleService.getRootCommentsByTime(articleId, createTime, id, limit);

        log.info("返回结果 /api/article/v1/{}/comments/createTimeDesc -> size={}", articleId,
                result.getComments() != null ? result.getComments().size() : 0);
        return AjaxResult.success(result);
    }

    /**
     * 查看n级评论的回复(按点赞排序)
     */
    @GetMapping("/{articleId}/comments/depth/hot")
    public AjaxResult getRepliesByHot(
            @PathVariable("articleId") Long articleId,
            CommentReplyQueryDTO queryDTO
    ) {
        log.info("进入请求 /api/article/v1/{}/comments/depth/hot -> 查看回复 {}", articleId, queryDTO);

        CommentListVO result = articleService.getRepliesByHot(articleId, queryDTO);

        log.info("返回结果 /api/article/v1/{}/comments/depth/hot -> size={}", articleId,
                result.getComments() != null ? result.getComments().size() : 0);
        return AjaxResult.success(result);
    }


    /**
     * 点赞/拉踩/无状态评论
     */
    @PutMapping("/{commentId}/vote")
    public AjaxResult voteComment(
            @PathVariable("commentId") Long commentId,
            @RequestParam("type") Integer type
    ) {
        log.info("进入请求 /api/article/v1/{}/vote -> 点赞/取消点赞评论 type={}", commentId, type);

        // 获取当前用户ID
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户未登录或获取用户ID失败");
        }


        articleService.voteComment(userId, commentId, type);

        log.info("返回结果 /api/article/v1/{}/vote -> OK", commentId);
        return AjaxResult.success();
    }

    @DeleteMapping("/{articleId}/comments/{commentId}")
    public AjaxResult deleteComment(@PathVariable("articleId") Long articleId,
                                    @PathVariable("commentId") Long commentId) {
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        articleService.deleteComment(userId, articleId, commentId);
        return AjaxResult.success();
    }

    // ==================== 文章 Feed 流 ====================

    /**
     * 获取文章 Feed 流（最新/推荐），使用游标分页
     */
    @GetMapping("/feed")
    public AjaxResult getArticleFeed(ArticleFeedQueryDTO queryDTO) {
        log.info("进入请求 /api/article/v1/feed -> feedType={}, limit={}, lastPublishedAt={}, lastScore={}, lastId={}",
                queryDTO.getFeedType(), queryDTO.getLimit(),
                queryDTO.getLastPublishedAt(), queryDTO.getLastScore(), queryDTO.getLastId());

        ArticleCursorPageVO<ArticleFeedVO> result = articleService.getArticleFeed(queryDTO);

        log.info("返回结果 /api/article/v1/feed -> size={}, nextPublishedAt={}, nextScore={}, nextId={}",
                result.getRecords() != null ? result.getRecords().size() : 0,
                result.getLastPublishedAt(), result.getLastScore(), result.getLastId());

        return AjaxResult.success(result);
    }

    // ==================== 文章点赞 ====================

    /**
     * 设置文章点赞状态（点赞/取消点赞）
     */
    @PutMapping("/{articleId}/like")
    public AjaxResult toggleArticleLike(
            @PathVariable("articleId") Long articleId,
            @RequestParam("isLike") Boolean isLike
    ) {
        log.info("进入请求 /api/article/v1/{}/like?isLike={} -> 设置文章点赞状态", articleId, isLike);

        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            throw new LogoutErrorException(HttpStatus.UNAUTHORIZED, "用户未登录或获取用户ID失败");
        }

        int result = articleService.toggleArticleLike(userId, articleId, isLike);
        boolean liked = result == 1;

        log.info("返回结果 /api/article/v1/{}/like -> {}", articleId, liked ? "已点赞" : "已取消点赞");
        return AjaxResult.success(liked);
    }

    /**
     * 获取用户对文章的点赞状态
     */
    @GetMapping("/{articleId}/like-status")
    public AjaxResult getArticleLikeStatus(
            @PathVariable("articleId") Long articleId
    ) {
        log.info("进入请求 /api/article/v1/{}/like-status -> 获取文章点赞状态", articleId);

        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            // 未登录时点赞状态默认为 false，避免前端误判为未授权而弹出登录框
            return AjaxResult.success(false);
        }

        boolean liked = articleService.getArticleLikeStatus(userId, articleId);

        log.info("返回结果 /api/article/v1/{}/like-status -> {}", articleId, liked);
        return AjaxResult.success(liked);
    }

    // ==================== 文章收藏 ====================

    /**
     * 设置文章收藏状态（收藏/取消收藏）
     */
    @PutMapping("/{articleId}/star")
    public AjaxResult toggleArticleStar(
            @PathVariable("articleId") Long articleId,
            @RequestParam("isStar") Boolean isStar
    ) {
        log.info("进入请求 /api/article/v1/{}/star?isStar={} -> 设置文章收藏状态", articleId, isStar);

        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户未登录或获取用户ID失败");
        }

        int result = articleService.toggleArticleStar(userId, articleId, isStar);
        boolean starred = result == 1;

        log.info("返回结果 /api/article/v1/{}/star -> {}", articleId, starred ? "已收藏" : "已取消收藏");
        return AjaxResult.success(starred);
    }

    /**
     * 获取用户对文章的收藏状态
     */
    @GetMapping("/{articleId}/star-status")
    public AjaxResult getArticleStarStatus(
            @PathVariable("articleId") Long articleId
    ) {
        log.info("进入请求 /api/article/v1/{}/star-status -> 获取文章收藏状态", articleId);

        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            // 未登录时收藏状态默认为 false，避免前端误判为未授权而弹出登录框
            return AjaxResult.success(false);
        }

        boolean starred = articleService.getArticleStarStatus(userId, articleId);

        log.info("返回结果 /api/article/v1/{}/star-status -> {}", articleId, starred);
        return AjaxResult.success(starred);
    }
}



