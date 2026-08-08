package com.anon.spaceblogserver.modules.article.cache;

import com.alibaba.fastjson.JSON;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.constants.ArticleStatusConstant;
import com.anon.spaceblogserver.modules.article.constants.RedisKeyConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 文章热点缓存服务
 *
 * <p>用于缓存频繁被访问的文章详情，提高用户体验并减轻数据库压力。
 * <p>工作机制：
 * <ol>
 *   <li>每次文章详情回源数据库（缓存未命中）时，调用 {@link #recordRead} 自增访问计数；</li>
 *   <li>当访问计数达到阈值 {@code hot-threshold} 时，将文章详情写入 Redis 缓存；</li>
 *   <li>缓存持续 {@code hot-duration-minutes} 分钟，到期后自动失效，重新开始计数。</li>
 * </ol>
 * <p>配置项见 application.yml 的 {@code spaceblog.article-cache} 块，修改阈值或时长即可调整，无需改动代码。
 */
@Slf4j
@Component
public class ArticleCacheService {

    @Value("${spaceblog.article-cache.enabled:true}")
    private boolean enabled;

    /**
     * 达到"频繁访问"状态的访问次数阈值
     */
    @Value("${spaceblog.article-cache.hot-threshold:10}")
    private int hotThreshold;

    /**
     * 热点文章缓存持续时长（分钟），同时作为访问计数的统计窗口
     */
    @Value("${spaceblog.article-cache.hot-duration-minutes:60}")
    private int hotDurationMinutes;

    private final StringRedisTemplate stringRedisTemplate;

    public ArticleCacheService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 读取热点缓存
     *
     * @param articleId 文章 ID
     * @return 缓存数据；未命中或解析失败时返回 null
     */
    public ArticleHotCacheData get(Long articleId) {
        if (!enabled) {
            return null;
        }
        String cacheKey = RedisKeyConstants.ARTICLES_HOT_CACHE_KEY + articleId;
        String json = stringRedisTemplate.opsForValue().get(cacheKey);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            ArticleHotCacheData cacheData = JSON.parseObject(json, ArticleHotCacheData.class);
            if (cacheData == null || cacheData.getArticle() == null) {
                return null;
            }
            log.debug("文章 {} 命中热点缓存", articleId);
            return cacheData;
        } catch (Exception e) {
            log.warn("文章 {} 热点缓存解析失败，忽略缓存并删除", articleId, e);
            stringRedisTemplate.delete(cacheKey);
            return null;
        }
    }

    /**
     * 记录一次文章详情访问（缓存未命中回源数据库后调用）
     *
     * <p>仅公开文章参与计数；访问计数达到阈值后将该文章写入热点缓存。
     *
     * @param articleId 文章 ID
     * @param data      文章详情缓存数据（含文章、标签、内容块或 Markdown 原文）
     */
    public void recordRead(Long articleId, ArticleHotCacheData data) {
        if (!enabled) {
            return;
        }
        Article article = data.getArticle();
        // 仅公开文章才可能成为热点，草稿/归档文章不缓存
        if (article == null || article.getStatus() == null
                || article.getStatus() != ArticleStatusConstant.STATUS_PUBLISHED) {
            return;
        }
        String cacheKey = RedisKeyConstants.ARTICLES_HOT_CACHE_KEY + articleId;
        // 热点缓存已存在：说明该文章已是热点，无需重新计数，仅刷新 TTL 延长缓存时间
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(cacheKey))) {
            stringRedisTemplate.expire(cacheKey, hotDurationMinutes, TimeUnit.MINUTES);
            log.debug("文章 {} 已在热点缓存中，仅刷新缓存 TTL", articleId);
            return;
        }
        String countKey = RedisKeyConstants.ARTICLES_HOT_ACCESS_COUNT_KEY + articleId;
        // 自增访问计数（INCR 原子自增）
        Long count = stringRedisTemplate.opsForValue().increment(countKey);
        // 每次访问刷新统计窗口 TTL（滑动窗口）
        stringRedisTemplate.expire(countKey, hotDurationMinutes, TimeUnit.MINUTES);
        if (count == null) {
            log.warn("文章 {} 访问计数自增失败", articleId);
            return;
        }
        if (count < hotThreshold) {
            return;
        }
        // 达到阈值，写入热点缓存（setIfAbsent 避免并发重复写入）
        Boolean set = stringRedisTemplate.opsForValue()
                .setIfAbsent(cacheKey, JSON.toJSONString(data), hotDurationMinutes, TimeUnit.MINUTES);
        // 重置访问计数
        stringRedisTemplate.delete(countKey);
        if (Boolean.TRUE.equals(set)) {
            log.info("文章 {} 访问次数达到阈值 {}，已加入热点缓存，持续 {} 分钟",
                    articleId, hotThreshold, hotDurationMinutes);
        }
    }

    /**
     * 失效热点缓存（文章更新状态/内容时调用，避免缓存与数据库不一致）
     *
     * @param articleId 文章 ID
     */
    public void remove(Long articleId) {
        String cacheKey = RedisKeyConstants.ARTICLES_HOT_CACHE_KEY + articleId;
        String countKey = RedisKeyConstants.ARTICLES_HOT_ACCESS_COUNT_KEY + articleId;
        stringRedisTemplate.delete(List.of(cacheKey, countKey));
        log.debug("文章 {} 热点缓存已失效", articleId);
    }
}
