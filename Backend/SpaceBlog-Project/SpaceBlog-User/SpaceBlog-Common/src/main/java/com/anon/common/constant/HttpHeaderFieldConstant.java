package com.anon.common.constant;

public class HttpHeaderFieldConstant {


    //Cookie 认证
    public static final String COOKIE_NAME_Authorization = "Authorization";
    public static final int COOKIE_MAX_AGE_REMEMBER = 30 * 24 * 60 * 60;       // 30天（秒）
    public static final int COOKIE_MAX_AGE_NOT_REMEMBER = 3 * 60 * 60;         // 3小时（秒）

    //设备指纹 Header（用于 JWT 令牌绑定设备）
    public static final String HEADER_DEVICE_ID = "X-Device-Id";
}
