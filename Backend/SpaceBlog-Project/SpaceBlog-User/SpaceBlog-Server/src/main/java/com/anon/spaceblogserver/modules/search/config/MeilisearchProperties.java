package com.anon.spaceblogserver.modules.search.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Meilisearch 配置属性
 * <p>
 * 绑定 application.yml 中 meilisearch.* 配置项。
 * 由 {@link MeilisearchConfig} 上的 @EnableConfigurationProperties 注册为 Bean，
 * 此处不额外添加 @Component，避免重复注册。
 */
@Data
@ConfigurationProperties(prefix = "meilisearch")
public class MeilisearchProperties {

    /** Meilisearch 服务地址，默认 http://localhost:7700 */
    private String host = "http://localhost:7700";

    /** API Key（管理员权限用于索引管理，搜索可用只读 Key） */
    private String apiKey = "masterKey";

    /** 连接超时（毫秒） */
    private int connectionTimeout = 5000;

    /** 读取超时（毫秒） */
    private int readTimeout = 30000;
}
