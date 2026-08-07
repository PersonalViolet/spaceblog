package com.anon.common.constant;


public class JwtConstant {

    //30天   Token 有效期（单位：毫秒）
    public static final Long LOGIN_REMEMBER_EXPIRATION_TIME =  30L * 24 * 60 * 60 * 1000;
    //3小时   Token 有效期（单位：毫秒）
    public static final Long LOGIN_NOT_REMEMBER_EXPIRATION_TIME =  3L * 60 * 60 * 1000;
    //1天    Token 有效期（单位：毫秒）
    public static final Long DEFAULT_EXPIRATION_TIME =  24L * 60 * 60 * 1000;

    //365天  JWT 绝对过期时间（单位：毫秒）
    //说明：JWT 过期时间仅作为兜底上限，真正的会话有效期由 Redis 滑动续期控制。
    //      只要设备活跃（每次请求都刷新 Redis TTL），登录态即可持续延续。
    public static final Long LOGIN_ABSOLUTE_EXPIRATION_TIME = 365L * 24 * 60 * 60 * 1000;
}
