package com.anon.common.constant;

public class RedisKeyConstants {

    /**
     * 用户登录态 Redis key 前缀（用户端，Redis db 9）
     * 完整 key 格式：user:login:{userId}:{token}
     * 按 token 维度存储，每个设备拥有独立的登录态，支持多设备同时在线、按设备登出。
     */
    public static final String USER_LOGIN = "user:login:";

    /** 注册码 Redis key 前缀（与管端保持一致，存于 Redis db 8） */
    public static final String REGISTER_CODE = "register:code:";
}
