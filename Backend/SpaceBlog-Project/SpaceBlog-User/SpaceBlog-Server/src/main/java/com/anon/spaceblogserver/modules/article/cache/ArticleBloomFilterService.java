package com.anon.spaceblogserver.modules.article.cache;

import com.anon.spaceblogserver.modules.article.constants.RedisKeyConstants;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.LongCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 文章布隆过滤器服务（缓存穿透防护）
 *
 * <p>用于预判某个文章 ID 是否存在于 MySQL，拦截针对不存在 ID 的查询，避免缓存未命中后穿透到数据库。
 * <p>基于 Redisson 的 {@link RBloomFilter} 实现，底层存储在 Redis（key = {@link RedisKeyConstants#ARTICLES_BLOOM_FILTER_KEY}）。
 * <p>工作机制：
 * <ol>
 *   <li>应用启动时把全部文章 ID 全量加载进过滤器（含草稿/归档等所有状态，保证"已存在"的文章必然命中）；</li>
 *   <li>文章详情查询在缓存未命中、回源数据库前，先调用 {@link #maybeContains} 预判；
 *       <b>一定不存在</b>（过滤器判定不存在是确定的）时直接返回 404，不再访问 MySQL；</li>
 *   <li>文章创建成功后调用 {@link #add} 增量写入，保证新文章可被查询到。</li>
 * </ol>
 * <p>注意：
 * <ul>
 *   <li>布隆过滤器<b>不支持删除</b>，文章被删除后其 ID 仍可能命中（误判率内），只会多一次无效的数据库查询，不会产生正确性问题；</li>
 *   <li>过滤器判定"存在"可能存在误判（false positive），误判时仍会回源数据库校验，保证不误伤真实文章；</li>
 *   <li>本服务采用 <b>fail-open（失败放行）</b>策略：Redis 异常或未初始化时直接放行到数据库，保证功能可用性。</li>
 * </ul>
 * <p>配置项见 application.yml 的 {@code spaceblog.bloom-filter} 块。
 */
@Slf4j
@Component
public class ArticleBloomFilterService {

    @Value("${spaceblog.bloom-filter.enabled:true}")
    private boolean enabled;

    /**
     * 预计容纳的文章数量上限（影响位数组大小，超过后误判率上升但不影响正确性）
     */
    @Value("${spaceblog.bloom-filter.expected-insertions:100000}")
    private long expectedInsertions;

    /**
     * 期望误判率（越小占用空间越大）
     */
    @Value("${spaceblog.bloom-filter.false-probability:0.01}")
    private double falseProbability;

    private final RedissonClient redissonClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final ArticleMapper articleMapper;

    /**
     * 过滤器是否已完成初始化（含全量加载）
     * <p>启动初始化失败时保持 false，查询/写入直接放行（fail-open），不影响功能。
     */
    private volatile boolean initialized = false;

    public ArticleBloomFilterService(RedissonClient redissonClient,
                                     StringRedisTemplate stringRedisTemplate,
                                     ArticleMapper articleMapper) {
        this.redissonClient = redissonClient;
        this.stringRedisTemplate = stringRedisTemplate;
        this.articleMapper = articleMapper;
    }

    /**
     * 启动时初始化布隆过滤器：首次创建则全量加载全部文章 ID；
     * 已创建但上次加载未完成（异常中断）则补齐加载。
     */
    @PostConstruct
    public void init() {
        if (!enabled) {
            log.info("文章布隆过滤器已禁用，跳过初始化");
            return;
        }
        try {
            RBloomFilter<Long> filter = getBloomFilter();
            // tryInit 返回 true 表示本次调用完成了首次初始化；返回 false 表示之前已初始化
            boolean freshlyInitialized = filter.tryInit(expectedInsertions, falseProbability);
            // 用独立的标记 key 判断全量加载是否已完成（避免"初始化成功但加载中途崩溃"导致过滤器为空）
            boolean loadCompleted = Boolean.TRUE.equals(
                    stringRedisTemplate.hasKey(RedisKeyConstants.ARTICLES_BLOOM_FILTER_LOADED_KEY));
            if (freshlyInitialized || !loadCompleted) {
                loadAllArticleIds(filter);
                stringRedisTemplate.opsForValue().set(RedisKeyConstants.ARTICLES_BLOOM_FILTER_LOADED_KEY, "1");
            } else {
                log.info("文章布隆过滤器已存在且已加载完成，跳过全量加载");
            }
            initialized = true;
        } catch (Exception e) {
            // fail-open：初始化失败不阻断启动，查询走数据库
            initialized = false;
            log.error("文章布隆过滤器初始化失败，本次运行将 fail-open 直连数据库", e);
        }
    }

    /**
     * 预判文章 ID 是否可能存在于 MySQL。
     *
     * <p>返回 false 表示<b>一定不存在</b>（布隆过滤器无假阴性），可直接返回"文章不存在"；
     * 返回 true 表示可能存在（真存在或误判），需继续回源数据库校验。
     *
     * @param articleId 文章 ID
     * @return true=可能存在（放行查询数据库）；false=一定不存在（直接拦截）
     */
    public boolean maybeContains(Long articleId) {
        if (!enabled || !initialized || articleId == null) {
            return true; // fail-open：禁用/未初始化/参数为空时放行
        }
        try {
            return getBloomFilter().contains(articleId);
        } catch (Exception e) {
            log.warn("文章布隆过滤器查询失败，fail-open 放行，articleId={}", articleId, e);
            return true;
        }
    }

    /**
     * 将文章 ID 加入布隆过滤器（文章创建成功后调用）。
     *
     * <p>即使调用失败也不抛异常：最多导致该新文章查询穿透到数据库，不产生正确性问题。
     *
     * @param articleId 文章 ID
     */
    public void add(Long articleId) {
        if (!enabled || !initialized || articleId == null) {
            return;
        }
        try {
            getBloomFilter().add(articleId);
        } catch (Exception e) {
            log.warn("文章 ID 加入布隆过滤器失败，articleId={}", articleId, e);
        }
    }

    private RBloomFilter<Long> getBloomFilter() {
        return redissonClient.getBloomFilter(RedisKeyConstants.ARTICLES_BLOOM_FILTER_KEY, LongCodec.INSTANCE);
    }

    private void loadAllArticleIds(RBloomFilter<Long> filter) {
        List<Long> allIds = articleMapper.selectAllArticleIds();
        if (allIds == null || allIds.isEmpty()) {
            log.info("当前没有文章，布隆过滤器全量加载完成（空）");
            return;
        }
        int added = 0;
        for (Long id : allIds) {
            if (id != null && filter.add(id)) {
                added++;
            }
        }
        log.info("文章布隆过滤器全量加载完成：共加载 {} 篇文章 ID", added);
    }
}
