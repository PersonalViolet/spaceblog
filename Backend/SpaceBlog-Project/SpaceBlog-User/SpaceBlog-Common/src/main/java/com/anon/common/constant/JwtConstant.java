package com.anon.common.constant;


public class JwtConstant {

    //30天   Token 有效期（单位：毫秒）
    public static final Long LOGIN_REMEMBER_EXPIRATION_TIME =  30L * 24 * 60 * 60 * 1000;
    //3小时   Token 有效期（单位：毫秒）
    public static final Long LOGIN_NOT_REMEMBER_EXPIRATION_TIME =  3L * 60 * 60 * 1000;
    //1天    Token 有效期（单位：毫秒）
    public static final Long DEFAULT_EXPIRATION_TIME =  24L * 60 * 60 * 1000;
}
