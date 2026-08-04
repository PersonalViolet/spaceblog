package com.anon.common.utils;

import com.anon.common.constant.JwtConstant;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JwtUtil {

    /** JWT 签名密钥对应的环境变量名 */
    private static final String SECRET_KEY_ENV = "SPACEBLOG_SECRET_KEY";

    /**
     * 签名密钥：优先从环境变量 {@link #SECRET_KEY_ENV} 读取；
     * 未配置时回退到默认密钥（仅用于本地开发），并输出告警日志。
     */
    private static final String SECRET_KEY = loadSecretKey();

    // 默认过期时间，24 小时
    public static final Long DEFAULT_EXPIRATION_TIME =  24L * 60 * 60 * 1000;

    private JwtUtil() {
    }

    /**
     * 加载 JWT 签名密钥。
     * <ul>
     *     <li>未配置环境变量：回退默认密钥并告警（仅限本地开发，生产环境请务必配置）</li>
     *     <li>已配置但密钥长度不足 32 字节：抛出异常快速失败，避免 HS256 弱密钥（需 ≥ 256 bit）</li>
     * </ul>
     */
    private static String loadSecretKey() {
        String envKey = System.getenv(SECRET_KEY_ENV);
        if (envKey == null || envKey.isBlank()) {
            log.warn("未配置环境变量 {}，使用默认 JWT 密钥（仅适用于本地开发，生产环境请务必配置）", SECRET_KEY_ENV);
            return "your_secret_keywahfowiahfiwoajdioawjdioawjwaoi";
        }
        if (envKey.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("环境变量 " + SECRET_KEY_ENV
                    + " 长度不足 32 字节，无法用于 HS256 签名（密钥至少需 256 bit）");
        }
        return envKey;
    }
    /**
     * 生成 JWT Token
     *
     * @param claims 自定义载荷信息
     * @return JWT Token 字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims) // 设置载荷
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + DEFAULT_EXPIRATION_TIME)) // 过期时间
                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256) // 新的签名方式
                .compact();
    }

    /**
     * 生成   JWT Token
     * @param claims 自定义载荷信息
     * @param expirationTime 自定义过期时间
     * @return JWT TOKEN 字符串
     */
    public static String generateToken(Map<String, Object> claims, Long expirationTime) {
        return Jwts.builder()
                .setClaims(claims) // 设置载荷
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // 过期时间
                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256) // 签名算法和密钥
                .compact();
    }
    /**
     * 从 Token 中解析载荷信息
     *
     * @param token JWT Token 字符串
     * @return 载荷内容（Claims）
     */
    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    /**
     * 验证 Token 是否有效
     *
     * @param token JWT Token 字符串
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().after(new Date()); // 检查是否过期
        } catch (JwtException | IllegalArgumentException e) {
            return false; // 无效或解析失败
        }
    }
}
