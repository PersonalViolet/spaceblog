package com.anon.spaceblogserver.modules.search.constants;

/**
 * 搜索模块 Redis Key 常量
 */
public class SearchRedisKeyConstants {

    /** 上次 ES 同步扫描时间戳（value: ISO-8601 字符串） */
    public static final String ES_SYNC_LAST_TIME = "search:es:sync:article:last_time";

    /** ES 同步失败的文章 ID 集合（Redis Set，member: 文章 ID 字符串） */
    public static final String ES_SYNC_FAILED_IDS = "search:es:sync:article:failed_ids";
}
