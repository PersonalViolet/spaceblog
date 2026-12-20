package com.anon.spaceblogserver.modules.search.scheduler;

import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;
import com.anon.spaceblogserver.modules.article.api.ArticleReadApi;
import com.anon.spaceblogserver.modules.search.constants.SearchRedisKeyConstants;
import com.anon.spaceblogserver.modules.search.document.ArticleDocument;
import com.anon.spaceblogserver.modules.search.service.ArticleSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 文章 Meilisearch 同步定时任务
 * <p>
 * 每5分钟执行一次：
 * 1. 从 MySQL 读取 update_time >= lastSyncTime 的增量文章，以及上次写入失败的文章
 * 2. 批量写入 Meilisearch
 * 3. 批量写入失败则逐条重试，单条失败的 ID 记入 Redis Set，下次调度重试
 */
@Component
@Slf4j
public class ArticleMeiliSyncScheduler {

    private final StringRedisTemplate stringRedisTemplate;
    private final ArticleReadApi articleReadApi;
    private final ArticleSearchService articleSearchService;

    public ArticleMeiliSyncScheduler(StringRedisTemplate stringRedisTemplate,
                                     ArticleReadApi articleReadApi,
                                     ArticleSearchService articleSearchService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.articleReadApi = articleReadApi;
        this.articleSearchService = articleSearchService;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void syncArticlesToMeilisearch() {
        log.info("开始执行文章 Meilisearch 同步任务...");

        // 1. 从 Redis 读取上次同步时间
        // 以查询前的时间为界，避免同步过程中恢复的文章被跳过。DATETIME 精度为秒。
        Instant syncStart = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        Instant lastSyncTime = getLastSyncTime();

        // 2. 从 Redis Set 读取上次失败的文章 ID
        List<Long> failedIds = getFailedIds();

        // 3. 查询需要同步的文章
        List<ArticleWithUsernameVO> articles = articleReadApi.getArticlesForEsSync(lastSyncTime, failedIds);
        if (articles == null || articles.isEmpty()) {
            log.info("无需同步的文章数据，任务结束。");
            updateLastSyncTime(syncStart);
            return;
        }

        log.info("查询到 {} 篇文章需要同步到 Meilisearch", articles.size());

        // 4. 转换为 ArticleDocument
        List<ArticleDocument> documents = articles.stream()
                .map(this::convertToDocument)
                .collect(Collectors.toList());

        // 5. 批量写入 Meilisearch
        List<Long> newFailedIds = batchSaveToMeilisearch(documents);

        // 6. 更新 Redis 状态
        updateSyncState(failedIds, newFailedIds, syncStart);

        log.info("文章 Meilisearch 同步任务执行完成。成功: {}, 失败: {}",
                documents.size() - newFailedIds.size(), newFailedIds.size());
    }

    /**
     * 从 Redis 读取上次同步时间，首次运行返回 Instant.EPOCH（全量同步）
     */
    private Instant getLastSyncTime() {
        String value = stringRedisTemplate.opsForValue().get(SearchRedisKeyConstants.MEILI_SYNC_LAST_TIME);
        if (value == null || value.isBlank()) {
            log.info("首次同步，将全量同步所有文章到 Meilisearch");
            return Instant.EPOCH;
        }
        return Instant.parse(value);
    }

    /**
     * 从 Redis Set 读取上次同步失败的文章 ID
     */
    private List<Long> getFailedIds() {
        Set<String> members = stringRedisTemplate.opsForSet().members(SearchRedisKeyConstants.MEILI_SYNC_FAILED_IDS);
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    /**
     * 批量写入 Meilisearch，失败则逐条重试，返回最终仍然失败的文章 ID 列表
     */
    private List<Long> batchSaveToMeilisearch(List<ArticleDocument> documents) {
        List<Long> failedIds = new ArrayList<>();

        try {
            articleSearchService.saveBatchArticles(documents);
            return failedIds;
        } catch (Exception e) {
            log.warn("批量写入 Meilisearch 失败，回退为逐条写入。错误: {}", e.getMessage());
        }

        // 逐条重试
        for (ArticleDocument doc : documents) {
            try {
                articleSearchService.saveArticle(doc);
            } catch (Exception e) {
                log.error("文章 [id={}] 写入 Meilisearch 失败，记入重试队列。错误: {}", doc.getId(), e.getMessage());
                failedIds.add(doc.getId());
            }
        }

        return failedIds;
    }

    /**
     * 更新 Redis 同步状态：
     * 1. 移除旧的失败 ID（已重试成功的）
     * 2. 写入新的失败 ID
     * 3. 更新同步时间戳
     */
    private void updateSyncState(List<Long> oldFailedIds, List<Long> newFailedIds, Instant syncStart) {
        // 清除旧的失败集合中已成功的 ID
        if (!oldFailedIds.isEmpty()) {
            List<Long> succeededIds = oldFailedIds.stream()
                    .filter(id -> !newFailedIds.contains(id))
                    .collect(Collectors.toList());
            if (!succeededIds.isEmpty()) {
                String[] toRemove = succeededIds.stream()
                        .map(String::valueOf)
                        .toArray(String[]::new);
                stringRedisTemplate.opsForSet().remove(SearchRedisKeyConstants.MEILI_SYNC_FAILED_IDS, (Object[]) toRemove);
            }
        }

        // 写入新的失败 ID
        if (!newFailedIds.isEmpty()) {
            String[] toAdd = newFailedIds.stream()
                    .map(String::valueOf)
                    .toArray(String[]::new);
            stringRedisTemplate.opsForSet().add(SearchRedisKeyConstants.MEILI_SYNC_FAILED_IDS, toAdd);
        }

        // 更新同步时间戳
        updateLastSyncTime(syncStart);
    }

    /**
     * 保存本轮查询的起始时间
     */
    private void updateLastSyncTime(Instant syncStart) {
        stringRedisTemplate.opsForValue().set(
                SearchRedisKeyConstants.MEILI_SYNC_LAST_TIME,
                syncStart.toString()
        );
    }

    /**
     * ArticleWithUsernameVO → ArticleDocument 字段映射
     */
    private ArticleDocument convertToDocument(ArticleWithUsernameVO article) {
        ArticleDocument doc = new ArticleDocument();
        doc.setId(article.getId());
        doc.setTitle(article.getTitle());
        doc.setSummary(article.getSummary());
        doc.setCoverAssetUrl(article.getCoverAssetUrl());
        doc.setCoverAssetId(article.getCoverAssetId());
        doc.setLikes(article.getLikes());
        doc.setStars(article.getStars());
        doc.setViews(article.getViews());
        doc.setIsShow(article.getIsShow());
        doc.setStatus(article.getStatus());
        doc.setContentFormat(article.getContentFormat());
        doc.setPublishedAt(article.getPublishedAt());
        doc.setCreateTime(article.getCreateTime());
        doc.setUpdateTime(article.getUpdateTime());
        doc.setAuthorId(parseLongSafe(article.getUserCreateBy()));
        doc.setAuthor(article.getUsername());
        return doc;
    }

    private Long parseLongSafe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
