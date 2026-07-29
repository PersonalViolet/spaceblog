package com.anon.common.constant;

public class RedisLuaConstants {
    public static final String BASE_PATH = "redis/lua/";
    public static final String SET_PATH = BASE_PATH + "set/";
    public static final String HASH_SORTEDSET_PATH = BASE_PATH + "get/";
    public static final String ARTICLE_COMMENTS_VOTE_LUA_SCRIPT_PATH = BASE_PATH + "article_comments_vote.lua";
    public static final String ARTICLE_VIEWS_LUA_SCRIPT_PATH = BASE_PATH + "article_views.lua";
    public static final String DEL_ARTICLES_VIEWS_LUA_SCRIPT_PATH = BASE_PATH + "del_articles_views.lua";
    public static final String BATCH_REMOVE_MEMBERS_FROM_SET_LUA_SCRIPT_PATH = SET_PATH + "batch_remove_members_from_set.lua";
    public static final String INSERT_UPDATE_WITH_LIMIT_CACHE_SIZE_PATH = HASH_SORTEDSET_PATH + "insert_update_with_limit_cache_size.lua";
    public static final String ARTICLE_LIKE_TOGGLE_LUA_SCRIPT_PATH = BASE_PATH + "article_like_toggle.lua";
}
