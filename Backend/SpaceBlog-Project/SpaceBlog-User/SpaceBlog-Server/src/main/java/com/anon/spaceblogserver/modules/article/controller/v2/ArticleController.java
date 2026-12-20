package com.anon.spaceblogserver.modules.article.controller.v2;

import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.FilePathConstants;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleMarkdownDetailVO;
import com.anon.spaceblogserver.modules.article.constants.ArticleUploadPathConstant;
import com.anon.spaceblogserver.modules.article.service.ArticleService;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文章 v2 接口 — 支持 Markdown 格式
 *
 * <p>与 v1（{@code /api/article/v1}）的区别：
 * <ul>
 *   <li>文章内容以 Markdown 原文存储（不拆分成 Block）</li>
 *   <li>封面图片作为独立的 {@code MultipartFile} 参数传递</li>
 *   <li>返回详情时直接返回 {@code contentMd} 字符串</li>
 * </ul>
 *
 * <p>v1 接口保持不变，两个版本独立共存。
 */
@Slf4j
@RestController("articleControllerV2")
@RequestMapping(ApiPrefixConstant.ARTICLE + VersionConstant.V2)
public class ArticleController extends BaseController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private UserReadApi userReadApi;
    @Autowired
    private FileWriteApi fileWriteApi;

    /**
     * 保存 / 发布 Markdown 格式的文章
     *
     * <p>请求格式：{@code multipart/form-data}
     *
     * @param articleMarkdownDraftDTOJson JSON 序列化的 {@link ArticleMarkdownDraftDTO}
     * @param coverImage                  封面图片（可选）
     * @return 操作结果
     */
    @PostMapping(value = "/draft", consumes = "multipart/form-data")
    public AjaxResult saveMarkdownArticle(
            @RequestPart("articleMarkdownDraftDTOJSON") String articleMarkdownDraftDTOJson,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {

        ArticleMarkdownDraftDTO dto = JSON.parseObject(
                articleMarkdownDraftDTOJson, ArticleMarkdownDraftDTO.class);
        log.info("进入请求 /api/article/v2/draft -> {}", dto);
        articleService.saveMarkdownArticle(dto, coverImage);
        log.info("请求 /api/article/v2/draft 完成");
        return AjaxResult.success();
    }

    /**
     * 获取 Markdown 格式的文章详情
     *
     * @param userId    文章作者的用户 ID
     * @param articleId 文章 ID
     * @return Markdown 文章详情
     */
    @GetMapping("/{userId}/{articleId}")
    public AjaxResult getMarkdownArticle(
            @PathVariable("userId") Long userId,
            @PathVariable("articleId") Long articleId) {

        log.info("进入请求 /api/article/v2/{}/{} -> 获取 Markdown 文章", userId, articleId);
        ArticleMarkdownDetailVO vo = articleService.getMarkdownArticleByArticleId(userId, articleId);
        log.info("返回结果 /api/article/v2/{}/{} -> {}", userId, articleId, vo);
        return AjaxResult.success(vo);
    }

    /**
     * 更新 Markdown 格式的文章（v2 编辑接口）
     *
     * <p>请求格式：{@code multipart/form-data}
     *
     * @param articleMarkdownDraftDTOJson JSON 序列化的 {@link ArticleMarkdownDraftDTO}
     * @param coverImage                  封面图片（可选，不传则保留原封面）
     * @param userId                      文章作者的用户 ID
     * @param articleId                   文章 ID
     * @return 操作结果
     */
    @PutMapping(value = "/{userId}/{articleId}", consumes = "multipart/form-data")
    public AjaxResult updateMarkdownArticle(
            @RequestPart("articleMarkdownDraftDTOJSON") String articleMarkdownDraftDTOJson,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            @PathVariable("userId") Long userId,
            @PathVariable("articleId") Long articleId) {

        ArticleMarkdownDraftDTO dto = JSON.parseObject(
                articleMarkdownDraftDTOJson, ArticleMarkdownDraftDTO.class);
        log.info("进入请求 PUT /api/article/v2/{}/{} -> {}", userId, articleId, dto);
        articleService.updateMarkdownArticle(dto, coverImage, articleId);
        return AjaxResult.success();
    }

    /**
     * 编辑器内上传图片（v2 专用）
     *
     * <p>上传图片到 OSS，返回图片 URL 和对应的 Markdown 图片语法，
     * 前端可直接在 TipTap 编辑器中展示图片。
     *
     * @param image 图片文件
     * @return { url: "https://...", markdown: "![alt](url)" }
     */
    @PostMapping("/upload-image")
    public AjaxResult uploadEditorImage(@RequestPart("image") MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return AjaxResult.error(HttpStatus.BAD_REQUEST, "图片文件不能为空");
        }

        // 获取当前用户 ID
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户未登录");
        }

        // 上传到 OSS
        String relativePath = FilePathConstants.USER + userId
                + ArticleUploadPathConstant.ARTICLE_UPLOAD_PATH + "/editor";
        String url = fileWriteApi.uploadImage(image, relativePath);
        log.info("编辑器图片上传成功，url={}", url);

        // 返回 URL 和 Markdown 语法
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("markdown", "![](" + url + ")");
        return AjaxResult.success(result);
    }

    @DeleteMapping("/{articleId}")
    public AjaxResult deleteArticle(@PathVariable("articleId") Long articleId) {
        articleService.deleteArticle(articleId);
        return AjaxResult.success();
    }
}
