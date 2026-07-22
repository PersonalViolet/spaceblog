package com.anon.spaceblogserver.modules.search.constants;

/**
 * 搜索模块 Redis Key 常量
 */
public class SearchRedisKeyConstants {

    /** 上次 Meilisearch 同步扫描时间戳（value: ISO-8601 字符串） */
    public static final String MEILI_SYNC_LAST_TIME = "search:meili:sync:article:last_time";

    /** Meilisearch 同步失败的文章 ID 集合（Redis Set，member: 文章 ID 字符串） */
    public static final String MEILI_SYNC_FAILED_IDS = "search:meili:sync:article:failed_ids";
}
