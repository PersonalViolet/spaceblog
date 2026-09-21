package com.anon.spaceblogserver.modules.article.service.impl;

import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import com.anon.common.POJO.Entity.ArticleAsset;
import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleContent;
import com.anon.spaceblogserver.modules.article.cache.ArticleBloomFilterService;
import com.anon.spaceblogserver.modules.article.constants.ArticleContentFormatConstant;
import com.anon.spaceblogserver.modules.article.constants.ArticleStatusConstant;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import com.anon.spaceblogserver.modules.user.api.UserWriteApi;
import com.anon.spaceblogserver.modules.user.mapper.UserProfileMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsyncSaveServiceImplTest {

    @Mock
    private FileWriteApi fileWriteApi;
    @Mock
    private ArticleMapper articleMapper;
    @Mock
    private ArticleBloomFilterService articleBloomFilterService;
    @Mock
    private TagService tagService;
    @Mock
    private UserProfileMapper userProfileMapper;
    @Mock
    private UserWriteApi userWriteApi;

    @Captor
    private ArgumentCaptor<Article> articleCaptor;
    @Captor
    private ArgumentCaptor<ArticleContent> articleContentCaptor;
    @Captor
    private ArgumentCaptor<ArticleAsset> articleAssetCaptor;

    private AsyncSaveServiceImpl asyncSaveService;

    private final Long userId = 1L;
    private final String username = "testUser";

    private ArticleMarkdownDraftDTO publishedDto;
    private ArticleMarkdownDraftDTO draftDto;
    private MultipartFile coverImage;

    @BeforeEach
    void setUp() {
        asyncSaveService = new AsyncSaveServiceImpl(
                fileWriteApi, articleMapper, articleBloomFilterService,
                tagService, userProfileMapper, userWriteApi);

        // 已发布文章 DTO
        publishedDto = new ArticleMarkdownDraftDTO();
        publishedDto.setTitle("  Test Article Title  ");
        publishedDto.setSummary("Test Summary");
        publishedDto.setContentMd("# Hello World\n\nThis is a test article.");
        publishedDto.setIsPublished(true);
        publishedDto.setRemark("test remark");
        publishedDto.setTags(List.of("java", "spring"));

        // 草稿文章 DTO
        draftDto = new ArticleMarkdownDraftDTO();
        draftDto.setTitle("Draft Title");
        draftDto.setSummary("Draft Summary");
        draftDto.setContentMd("# Draft content");
        draftDto.setIsPublished(false);
        draftDto.setRemark(null);
        draftDto.setTags(null);

        // 模拟封面图片
        coverImage = new MockMultipartFile("cover", "cover.jpg", "image/jpeg", "test-image".getBytes());
    }

    // ==================== 辅助方法 ====================

    /** 模拟 MyBatis 插入 Article 后自动回填 ID */
    private void mockInsertArticleReturnsId(Long articleId) {
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(articleId);
            return 1;
        }).when(articleMapper).insertArticle(any(Article.class));
    }

    /** 模拟 MyBatis 插入 ArticleAsset 后自动回填 ID */
    private void mockInsertArticleAssetReturnsId() {
        doAnswer(invocation -> {
            ArticleAsset asset = invocation.getArgument(0);
            asset.setId(999L);
            return 1;
        }).when(articleMapper).insertArticleAsset(any(ArticleAsset.class));
    }

    /** 模拟所有 Mapper 调用成功（默认路径：有封面、已发布、有标签） */
    private void mockAllSuccess(Long articleId) {
        when(fileWriteApi.uploadImage(any(MultipartFile.class), anyString())).thenReturn("http://example.com/cover.jpg");
        mockInsertArticleAssetReturnsId();
        mockInsertArticleReturnsId(articleId);
        when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);
        when(tagService.batchSaveTag(anyString(), anyLong(), anyList())).thenReturn(true);
        when(userProfileMapper.updateArticleCount(anyLong(), anyInt())).thenReturn(1);
    }

    // ==================== 正常流程 ====================

    @Nested
    class HappyPath {

        @Test
        void shouldSavePublishedArticleWithCoverAndTags() {
            // given
            mockAllSuccess(100L);

            // when
            asyncSaveService.saveMarkdownArticle(publishedDto, coverImage, userId, username);

            // then — 验证 Article 实体
            verify(articleMapper).insertArticle(articleCaptor.capture());
            Article savedArticle = articleCaptor.getValue();
            assertAll("Article 实体字段",
                    () -> assertEquals("Test Article Title", savedArticle.getTitle(), "标题应 trim"),
                    () -> assertEquals("Test Summary", savedArticle.getSummary()),
                    () -> assertEquals(ArticleContentFormatConstant.MARKDOWN, savedArticle.getContentFormat()),
                    () -> assertEquals(ArticleStatusConstant.STATUS_PUBLISHED, savedArticle.getStatus()),
                    () -> assertNotNull(savedArticle.getPublishedAt(), "已发布文章应有发布时间"),
                    () -> assertEquals(1, savedArticle.getVersion()),
                    () -> assertEquals("test remark", savedArticle.getRemark()),
                    () -> assertEquals(999L, savedArticle.getCoverAssetId()),
                    () -> assertEquals("http://example.com/cover.jpg", savedArticle.getCoverAssetUrl()),
                    () -> assertEquals(userId.toString(), savedArticle.getUserCreateBy()),
                    () -> assertEquals(userId.toString(), savedArticle.getUserUpdateBy()),
                    () -> assertNotNull(savedArticle.getCreateTime()),
                    () -> assertNotNull(savedArticle.getUpdateTime())
            );

            // then — 验证 ArticleContent
            verify(articleMapper).insertArticleContent(articleContentCaptor.capture());
            ArticleContent content = articleContentCaptor.getValue();
            assertAll("ArticleContent 字段",
                    () -> assertEquals(100L, content.getArticleId()),
                    () -> assertEquals(publishedDto.getContentMd(), content.getContentMd()),
                    () -> assertNotNull(content.getCreateTime()),
                    () -> assertNotNull(content.getUpdateTime())
            );

            // then — 验证交互
            verify(fileWriteApi).uploadImage(eq(coverImage), eq("user/1/article/cover"));
            verify(articleMapper).insertArticleAsset(articleAssetCaptor.capture());
            assertEquals("http://example.com/cover.jpg", articleAssetCaptor.getValue().getUrl());
            assertEquals(userId, articleAssetCaptor.getValue().getUserId());
            assertEquals(username, articleAssetCaptor.getValue().getOwnerUser());

            verify(articleBloomFilterService).add(100L);
            verify(tagService).batchSaveTag("article", 100L, List.of("java", "spring"));
            verify(userProfileMapper).updateArticleCount(userId, 1);
        }

        @Test
        void shouldSaveDraftArticleWithoutCoverAndTags() {
            // given
            mockInsertArticleReturnsId(200L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);
            when(userProfileMapper.updateArticleCount(anyLong(), anyInt())).thenReturn(1);

            // when
            asyncSaveService.saveMarkdownArticle(draftDto, null, userId, username);

            // then — 验证 Article 状态
            verify(articleMapper).insertArticle(articleCaptor.capture());
            Article savedArticle = articleCaptor.getValue();
            assertAll("草稿相关字段",
                    () -> assertEquals(ArticleStatusConstant.STATUS_DRAFT, savedArticle.getStatus()),
                    () -> assertNull(savedArticle.getPublishedAt(), "草稿应无发布时间"),
                    () -> assertNull(savedArticle.getCoverAssetId(), "无封面"),
                    () -> assertNull(savedArticle.getCoverAssetUrl(), "无封面 URL"),
                    () -> assertNull(savedArticle.getRemark(), "备注为空"),
                    () -> assertNull(savedArticle.getContentJson())
            );

            // then — 验证无封面上传、无标签绑定
            verify(fileWriteApi, never()).uploadImage(any(), anyString());
            verify(articleMapper, never()).insertArticleAsset(any());
            verify(tagService, never()).batchSaveTag(anyString(), anyLong(), anyList());
            verify(articleBloomFilterService).add(200L);
            verify(userProfileMapper).updateArticleCount(userId, 1);
        }

        @Test
        void shouldSaveArticleWithPublishedAtNullWhenIsPublishedIsNull() {
            // given
            publishedDto.setIsPublished(null);
            mockInsertArticleReturnsId(300L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);
            when(userProfileMapper.updateArticleCount(anyLong(), anyInt())).thenReturn(1);

            // when
            asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username);

            // then
            verify(articleMapper).insertArticle(articleCaptor.capture());
            Article savedArticle = articleCaptor.getValue();
            assertEquals(ArticleStatusConstant.STATUS_DRAFT, savedArticle.getStatus());
            assertNull(savedArticle.getPublishedAt());
        }
    }

    // ==================== 异常流程 ====================

    @Nested
    class CoverImageUpload {

        @Test
        void shouldThrowExceptionWhenCoverUploadFails() {
            // given
            when(fileWriteApi.uploadImage(any(MultipartFile.class), anyString())).thenReturn("http://example.com/cover.jpg");
            when(articleMapper.insertArticleAsset(any(ArticleAsset.class))).thenReturn(0);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, coverImage, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("封面上传失败"));
        }

        @Test
        void shouldThrowExceptionWhenCoverAssetIdIsNull() {
            // given
            when(fileWriteApi.uploadImage(any(MultipartFile.class), anyString())).thenReturn("http://example.com/cover.jpg");
            // 插入成功但 ID 未回填
            doAnswer(invocation -> {
                return 1;
            }).when(articleMapper).insertArticleAsset(any(ArticleAsset.class));

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, coverImage, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("封面上传失败"));
        }
    }

    @Nested
    class ArticleSave {

        @Test
        void shouldThrowExceptionWhenInsertArticleFails() {
            // given
            when(articleMapper.insertArticle(any(Article.class))).thenReturn(0);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("保存文章失败"));
        }

        @Test
        void shouldThrowExceptionWhenArticleIdIsNull() {
            // given
            doAnswer(invocation -> {
                return 1;
            }).when(articleMapper).insertArticle(any(Article.class));

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("保存文章失败"));
        }
    }

    @Nested
    class ArticleContentSave {

        @Test
        void shouldThrowExceptionWhenInsertContentFails() {
            // given
            mockInsertArticleReturnsId(100L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(0);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("保存文章内容失败"));
        }
    }

    @Nested
    class TagBinding {

        @Test
        void shouldThrowExceptionWhenTagNameTooLong() {
            // given
            publishedDto.setTags(List.of("a".repeat(65))); // 超过 64 字符
            mockInsertArticleReturnsId(100L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.BAD_REQUEST, exception.getCode());
            assertTrue(exception.getMessage().contains("标签名称长度不能超过"));
        }

        @Test
        void shouldThrowExceptionWhenTagCountExceedsMax() {
            // given
            publishedDto.setTags(Collections.nCopies(11, "tag"));
            mockInsertArticleReturnsId(100L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.BAD_REQUEST, exception.getCode());
            assertTrue(exception.getMessage().contains("最多只能绑定"));
        }

        @Test
        void shouldThrowExceptionWhenBatchSaveTagFails() {
            // given
            mockInsertArticleReturnsId(100L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);
            when(tagService.batchSaveTag(anyString(), anyLong(), anyList())).thenReturn(false);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("保存文章标签失败"));
        }
    }

    @Nested
    class UserProfileUpdate {

        @Test
        void shouldThrowExceptionWhenUpdateArticleCountFails() {
            // given
            mockInsertArticleReturnsId(100L);
            when(articleMapper.insertArticleContent(any(ArticleContent.class))).thenReturn(1);
            when(userProfileMapper.updateArticleCount(anyLong(), anyInt())).thenReturn(0);

            // when & then
            ClientException exception = assertThrows(ClientException.class,
                    () -> asyncSaveService.saveMarkdownArticle(publishedDto, null, userId, username));
            assertEquals(HttpStatus.ERROR, exception.getCode());
            assertTrue(exception.getMessage().contains("更新用户文章数失败"));
        }
    }
}