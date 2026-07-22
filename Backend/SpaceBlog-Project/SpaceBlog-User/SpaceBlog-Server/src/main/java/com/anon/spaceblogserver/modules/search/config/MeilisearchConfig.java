package com.anon.spaceblogserver.modules.search.config;

import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Config;
import com.meilisearch.sdk.Index;
import com.meilisearch.sdk.exceptions.MeilisearchException;
import com.meilisearch.sdk.model.Settings;
import com.meilisearch.sdk.model.TaskInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * Meilisearch 配置类
 * <p>
 * 初始化 Meilisearch Client Bean，并在应用启动后自动创建/配置 article 索引
 */
@Configuration
@EnableConfigurationProperties(MeilisearchProperties.class)
@RequiredArgsConstructor
@Slf4j
public class MeilisearchConfig {

    private final MeilisearchProperties properties;

    /** 文章索引名称 */
    public static final String ARTICLE_INDEX_NAME = "article";

    /**
     * 创建 Meilisearch Client Bean
     */
    @Bean
    public Client meilisearchClient() {
        Config config = new Config(properties.getHost(), properties.getApiKey());
        Client client = new Client(config);
        log.info("Meilisearch Client 初始化完成，目标地址: {}", properties.getHost());
        return client;
    }

    /**
     * 应用启动后初始化索引配置（幂等操作）
     * <p>
     * 1. 确保 article 索引存在
     * 2. 配置可搜索字段、可过滤字段、可排序字段
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initArticleIndex() {
        try {
            Client client = meilisearchClient();

            // 1. 确保索引存在（幂等）
            try {
                TaskInfo task = client.createIndex(ARTICLE_INDEX_NAME, "id");
                log.info("创建 Meilisearch 索引 [{}]，taskUid: {}", ARTICLE_INDEX_NAME, task.getTaskUid());
            } catch (MeilisearchException e) {
                // 索引已存在，忽略
                log.info("Meilisearch 索引 [{}] 已存在，跳过创建", ARTICLE_INDEX_NAME);
            }

            // 2. 配置索引设置
            Index index = client.index(ARTICLE_INDEX_NAME);
            Settings settings = new Settings()
                    .setSearchableAttributes(new String[]{"title", "summary", "author"})
                    .setFilterableAttributes(new String[]{"status", "isShow", "authorId"})
                    .setSortableAttributes(new String[]{"createTime", "views", "likes", "id"});

            TaskInfo task = index.updateSettings(settings);
            log.info("Meilisearch 索引 [{}] 设置更新完成，taskUid: {}", ARTICLE_INDEX_NAME, task.getTaskUid());

        } catch (Exception e) {
            log.error("Meilisearch 索引初始化失败，请确认 Meilisearch 服务是否已启动", e);
        }
    }
}
