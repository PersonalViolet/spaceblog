package com.anon.common.utils;

import com.anon.common.constant.JwtConstant;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
public class JwtUtil {
    // 签名密钥
    // TODO  以后要改成从环境变量中读取
    private static final String SECRET_KEY = "your_secret_keywahfowiahfiwoajdioawjdioawjwaoi";
    // 默认过期时间，24 小时
    public static final Long DEFAULT_EXPIRATION_TIME =  24L * 60 * 60 * 1000;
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
