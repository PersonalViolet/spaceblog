package com.anon.spaceblogserver.modules.article.constants;

public class RedisKeyConstants {
    public static final String ARTICLES_VIEWS_USERS_KEY = "articles:views:users:";
    public static final String ARTICLES_VIEWS_DELTA_KEY = "articles:views:delta:";
    public static final String ARTICLES_VIEWS_LOCK_KEY = "articles:views:lock:";


    public static final String ARTICLES_COMMENTS_KEY = "articles:comments:";
    public static final String ARTICLES_COMMENTS_LIKES_USERS_KEY = "articles:comments:likes:users:";
    public static final String ARTICLES_COMMENTS_DISLIKES_USERS_KEY = "articles:comments:dislikes:users:";
    public static final String ARTICLES_COMMENTS_STATELESS_USERS_KEY = "articles:comments:stateless:users:";
    public static final String ARTICLES_COMMENTS_VOTES_LOCK_KEY = "articles:comments:votes:lock:";


    public static final String ARTICLES_COMMENTS_SHOWSTATUS_USERS_DATA_KEY = "articles:comments:showstatus:users:data:";
    public static final String ARTICLES_COMMENTS_SHOWSTATUS_USERS_TS_KEY = "articles:comments:showstatus:users:ts:";

    // Article Likes (文章点赞)
    public static final String ARTICLES_LIKES_USERS_KEY = "articles:likes:users:";
    public static final String ARTICLES_LIKES_LOCK_KEY = "articles:likes:lock:";

    // Article Stars (文章收藏)
    public static final String ARTICLES_STARS_USERS_KEY = "articles:stars:users:";
    public static final String ARTICLES_STARS_LOCK_KEY = "articles:stars:lock:";

    // Article Hot Cache (文章热点缓存)
    public static final String ARTICLES_HOT_CACHE_KEY = "articles:hot:cache:";              // 热点文章缓存内容，key = 前缀 + articleId
    public static final String ARTICLES_HOT_ACCESS_COUNT_KEY = "articles:hot:access:count:"; // 文章访问计数，key = 前缀 + articleId

    // Article Bloom Filter (文章布隆过滤器，缓存穿透防护)
    public static final String ARTICLES_BLOOM_FILTER_KEY = "articles:bloom:filter";        // Redisson RBloomFilter 名称（存全部文章 ID）
    public static final String ARTICLES_BLOOM_FILTER_LOADED_KEY = "articles:bloom:filter:loaded"; // 标记：布隆过滤器是否已完成启动全量加载

    // TTL
    public static final int ARTICLES_COMMENTS_COMMENTID_KEY_TTL = 24 * 3600;  //1天

    // expire time for keys (in seconds)
    public static final int ARTICLES_COMMENTS_SHOWSTATUS_USERS_DATA_KEY_EXPIRE_TIME = 7 * 24 * 3600; // 7 days

    // expire time for locks (in seconds)
    public static final int ARTICLES_COMMENTS_VOTES_LOCK_KEY_EXPIRE_TIME = 60;         // 1 minute
}
