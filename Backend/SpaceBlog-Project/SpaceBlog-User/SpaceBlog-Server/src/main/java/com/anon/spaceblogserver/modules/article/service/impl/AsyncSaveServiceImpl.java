package com.anon.spaceblogserver.modules.article.service.impl;

import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import com.anon.common.POJO.Entity.ArticleAsset;
import com.anon.common.constant.FilePathConstants;
import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleContent;
import com.anon.spaceblogserver.modules.article.cache.ArticleBloomFilterService;
import com.anon.spaceblogserver.modules.article.constants.ArticleContentFormatConstant;
import com.anon.spaceblogserver.modules.article.constants.ArticleStatusConstant;
import com.anon.spaceblogserver.modules.article.constants.ArticleUploadPathConstant;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import com.anon.spaceblogserver.modules.article.service.AsyncSaveService;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.api.UserWriteApi;
import com.anon.spaceblogserver.modules.user.constants.UserMessageSenderIdConstant;
import com.anon.spaceblogserver.modules.user.constants.UserMessageTargetTypeConstant;
import com.anon.spaceblogserver.modules.user.constants.UserMessageTypeConstant;
import com.anon.spaceblogserver.modules.user.mapper.UserProfileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

@Slf4j
@Service
public class AsyncSaveServiceImpl implements AsyncSaveService {

    private static final int MAX_TAG_COUNT = 10;
    private static final int MAX_TAG_NAME_LENGTH = 64;

    private final FileWriteApi fileWriteApi;
    private final ArticleMapper articleMapper;
    private final ArticleBloomFilterService articleBloomFilterService;
    private final TagService tagService;
    private final UserProfileMapper userProfileMapper;
    private final UserWriteApi userWriteApi;

    public AsyncSaveServiceImpl(FileWriteApi fileWriteApi,
                                ArticleMapper articleMapper,
                                ArticleBloomFilterService articleBloomFilterService,
                                TagService tagService,
                                UserProfileMapper userProfileMapper,
                                UserWriteApi userWriteApi) {
        this.fileWriteApi = fileWriteApi;
        this.articleMapper = articleMapper;
        this.articleBloomFilterService = articleBloomFilterService;
        this.tagService = tagService;
        this.userProfileMapper = userProfileMapper;
        this.userWriteApi = userWriteApi;
    }

    /**
     * 异步执行 Markdown 文章的保存流程（封面上传、文章入库、标签绑定、用户文章数更新）。
     * <p>由校验通过后调用，将耗时的 IO 操作异步化，</p>
     * <p>减少请求响应时间，同时通过 {@link Transactional} 保证内部数据一致性。</p>
     *
     * @param dto         文章请求体
     * @param coverImage  封面图片（可为 null）
     * @param userId      当前用户 ID
     * @param username    当前用户名
     */
    @Override
    @Async("articleExecutor")
    @Transactional
    public void saveMarkdownArticle(ArticleMarkdownDraftDTO dto,
                                    MultipartFile coverImage,
                                    Long userId,
                                    String username) {
        // 1. 可选：上传封面图片
        Long coverAssetId = null;
        String coverAssetUrl = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            String relativePath = FilePathConstants.USER + userId
                    + ArticleUploadPathConstant.ARTICLE_UPLOAD_PATH + "/cover";
            String url = fileWriteApi.uploadImage(coverImage, relativePath);

            ArticleAsset articleAsset = new ArticleAsset();
            articleAsset.setUrl(url);
            articleAsset.setUserId(userId);
            articleAsset.setOwnerUser(username);
            articleAsset.setCreateTime(Instant.now());
            articleAsset.setUpdateTime(Instant.now());
            int r = articleMapper.insertArticleAsset(articleAsset);
            if (r <= 0 || articleAsset.getId() == null) {
                throw new ClientException(HttpStatus.ERROR, "封面上传失败");
            }
            coverAssetId = articleAsset.getId();
            coverAssetUrl = url;
        }

        // 2. 构建 Article 实体
        Article article = new Article();
        Boolean isPublished = dto.getIsPublished();
        if (isPublished == null || !isPublished) {
            article.setStatus(ArticleStatusConstant.STATUS_DRAFT);
            article.setPublishedAt(null);
        } else {
            article.setStatus(ArticleStatusConstant.STATUS_PUBLISHED);
            article.setPublishedAt(Instant.now());
        }
        article.setTitle(dto.getTitle().trim());
        article.setSummary(dto.getSummary());
        article.setContentFormat(ArticleContentFormatConstant.MARKDOWN);
        article.setVersion(1);
        article.setContentJson(null);
        article.setRemark(dto.getRemark());
        article.setCoverAssetId(coverAssetId);
        article.setCoverAssetUrl(coverAssetUrl);
        article.setUserCreateBy(userId != null ? userId.toString() : null);
        article.setUserUpdateBy(userId != null ? userId.toString() : null);
        article.setCreateTime(Instant.now());
        article.setUpdateTime(Instant.now());

        // 3. 插入 article 表
        int inserted = articleMapper.insertArticle(article);
        if (inserted <= 0 || article.getId() == null) {
            throw new ClientException(HttpStatus.ERROR, "保存文章失败");
        }
        Long articleId = article.getId();
        // 将新文章 ID 写入布隆过滤器，保证后续查询能命中（缓存穿透防护）
        articleBloomFilterService.add(articleId);

        // 4. 插入 article_content 表（Markdown 原文）
        ArticleContent articleContent = new ArticleContent();
        articleContent.setArticleId(articleId);
        articleContent.setContentMd(dto.getContentMd());
        articleContent.setCreateTime(Instant.now());
        articleContent.setUpdateTime(Instant.now());
        int contentInserted = articleMapper.insertArticleContent(articleContent);
        if (contentInserted <= 0) {
            throw new ClientException(HttpStatus.ERROR, "保存文章内容失败");
        }
        log.info("Markdown 文章内容已保存，articleId={}", articleId);

        // 5. 绑定标签
        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            if (dto.getTags().stream().anyMatch(tag -> tag.length() > MAX_TAG_NAME_LENGTH)) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "标签名称长度不能超过 " + MAX_TAG_NAME_LENGTH + " 个字符");
            }
            if (dto.getTags().size() > MAX_TAG_COUNT) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "最多只能绑定 " + MAX_TAG_COUNT + " 个标签");
            }
            Boolean isSaveTag = tagService.batchSaveTag(
                    TagTargetTypeConstant.ARTICLE.getCode(), articleId, dto.getTags(), userId);
            if (!isSaveTag) {
                throw new ClientException(HttpStatus.ERROR, "保存文章标签失败");
            }
        }

        // 6. 更新 x_user_profiles 表中的文章数
        int i = userProfileMapper.updateArticleCount(userId, 1);
        if (i <= 0) {
            log.error("更新用户文章数失败，用户userId={}, 文章变化量i={}", userId, i);
            throw new ClientException(HttpStatus.ERROR, "更新用户文章数失败");
        }
        log.info("更新用户文章数成功，用户userId={}, 文章变化量i={}", userId, i);
        String title = isPublished == Boolean.TRUE ? "你的文章" + article.getTitle() + "已发布" : "你的文章" + article.getTitle() + "已保存至草稿中";
        String content = isPublished == Boolean.TRUE ? "恭喜你，文章" + article.getTitle() + "已发布，欢迎访问！" : "恭喜你，文章" + article.getTitle() + "已保存至草稿中，欢迎编辑！";
        Message message = Message.builder()
                .userId(userId)
                .senderId(UserMessageSenderIdConstant.SYSTEM_SENDER_ID)
                .messageType(UserMessageTypeConstant.NORMAL)
                .title(title)
                .content(content)
                .targetType(UserMessageTargetTypeConstant.ARTICLE)
                .targetId(articleId)
                .build();
        userWriteApi.sendMessage(message);
    }
}