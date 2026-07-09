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

    // TTL
    public static final int ARTICLES_COMMENTS_COMMENTID_KEY_TTL = 24 * 3600;  //1天

    // expire time for keys (in seconds)
    public static final int ARTICLES_COMMENTS_SHOWSTATUS_USERS_DATA_KEY_EXPIRE_TIME = 7 * 24 * 3600; // 7 days

    // expire time for locks (in seconds)
    public static final int ARTICLES_COMMENTS_VOTES_LOCK_KEY_EXPIRE_TIME = 60;         // 1 minute
}
