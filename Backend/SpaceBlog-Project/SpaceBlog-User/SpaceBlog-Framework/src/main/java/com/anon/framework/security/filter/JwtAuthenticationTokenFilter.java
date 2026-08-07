package com.anon.framework.security.filter;

import com.alibaba.fastjson.JSON;
import com.anon.common.constant.HttpHeaderFieldConstant;
import com.anon.common.constant.RedisKeyConstants;
import com.anon.common.utils.JwtUtil;
import com.anon.framework.security.entity.MyUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取请求URI
        String requestURI = request.getRequestURI();

        //获取token：从 HttpOnly Cookie 中读取
        String token = extractTokenFromCookie(request);

        if (token == null || token.isEmpty()){
            log.info("未携带令牌,放行 :{}",requestURI);
            filterChain.doFilter(request,response);
            return;
        }
        if (token.equals("undefined")){
            log.info("令牌为无效值undefined,清空浏览器Cookie :{}",requestURI);
            clearAuthCookie(response);
            filterChain.doFilter(request,response);
            return;
        }

        log.info("获取到的令牌 -> {}",token);

        // 解析 Token（处理过期、无效等异常）
        Claims claims;
        try {
            claims = JwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            // 令牌已过期：清理 Redis 登录态缓存与浏览器 Cookie
            log.info("令牌已过期,清理Redis缓存与浏览器Cookie :{}", requestURI);
            Claims expiredClaims = e.getClaims();
            Integer expiredUserId = expiredClaims == null ? null : (Integer) expiredClaims.get("userId");
            if (expiredUserId != null){
                redisTemplate.delete(RedisKeyConstants.USER_LOGIN + expiredUserId + ":" + token);
                log.info("已清理过期令牌对应的Redis登录态 -> userId:{}", expiredUserId);
            }
            clearAuthCookie(response);
            filterChain.doFilter(request, response);
            return;
        } catch (JwtException e) {
            // 令牌无效（签名错误/格式错误等，无法解析用户）：仅清空浏览器 Cookie
            log.info("令牌无效,清空浏览器Cookie :{}", requestURI);
            clearAuthCookie(response);
            filterChain.doFilter(request, response);
            return;
        }
        log.info("令牌解析出来的数据 -> {}",claims);
        Integer id = (Integer)claims.get("userId");
        log.info("获取令牌中存储的id -> {}",id);
        //登录态 key 按 token 维度存储：user:login:{userId}:{token}，保证不同设备的登录态相互独立
        String userLoginKey = RedisKeyConstants.USER_LOGIN + id + ":" + token;
        Object redisObject = redisTemplate.opsForValue().get(userLoginKey);
        //脑残IDEA，redisObject == null 有可能为null，但就是提示错误
        if (redisObject == null){
            // Redis 登录态已过期或已被清除（如该设备已登出）：登录态失效，清空浏览器残留 Cookie
            log.info("Redis无登录态缓存,登录态已失效,清空浏览器Cookie -> {}",requestURI);
            clearAuthCookie(response);
            filterChain.doFilter(request,response);
            return;
        }

        String redisUser = redisObject.toString();
        log.info("根据键(userId:token)从redis获取到的值 -> {}",redisUser);
        if (redisUser == null || redisUser.isEmpty()){
            log.info("登录态内容为空,清空浏览器Cookie :{}",requestURI);
            clearAuthCookie(response);
            filterChain.doFilter(request, response);
            return;
        }
        MyUserDetails myUserDetails = JSON.parseObject(redisUser, MyUserDetails.class);
        //设备指纹校验：令牌绑定了生成它的设备，若当前请求的设备指纹不匹配，视为令牌在陌生设备上使用
        String boundDeviceId = claims.get("deviceId") == null ? null : claims.get("deviceId").toString();
        if (boundDeviceId != null && !boundDeviceId.isEmpty()){
            String requestDeviceId = request.getHeader(HttpHeaderFieldConstant.HEADER_DEVICE_ID);
            if (requestDeviceId == null || !requestDeviceId.equals(boundDeviceId)){
                // 指纹不匹配：判定令牌被复制到其他设备，清除 Redis 登录态与浏览器 Cookie，拒绝认证
                log.warn("设备指纹不匹配,令牌可能在陌生设备上使用,清除登录态 -> userId:{}", id);
                redisTemplate.delete(userLoginKey);
                clearAuthCookie(response);
                filterChain.doFilter(request, response);
                return;
            }
        }
        //滑动续期：设备一直活跃则有效期一直延续（刷新 Redis TTL 与 Cookie 有效期）
        Boolean remember = Boolean.TRUE.equals(claims.get("remember"));
        slidingRenew(userLoginKey, token, remember, response);
        //将用户信息存放在SecurityContextHolder.getContext()，后面的过滤器就可以获得用户信息了。这表明当前这个用户是登录过的，后续的拦截器就不用再拦截了
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken=new UsernamePasswordAuthenticationToken(myUserDetails,null,myUserDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        filterChain.doFilter(request,response);
    }

    /**
     * 滑动续期：设备保持活跃时，延长 Redis 登录态与浏览器 Cookie 的有效期
     * @param userLoginKey Redis 登录态 key
     * @param token        当前设备的 JWT token
     * @param remember     是否为"记住我"登录，决定续期时长（记住我 30 天，否则 3 小时）
     * @param response     HttpServletResponse，用于刷新 Cookie
     */
    private void slidingRenew(String userLoginKey, String token, boolean remember, HttpServletResponse response) {
        int cookieMaxAge;
        long ttlSeconds;
        if (remember) {
            cookieMaxAge = HttpHeaderFieldConstant.COOKIE_MAX_AGE_REMEMBER;     // 30 天
            ttlSeconds = TimeUnit.DAYS.toSeconds(30);
        } else {
            cookieMaxAge = HttpHeaderFieldConstant.COOKIE_MAX_AGE_NOT_REMEMBER; // 3 小时
            ttlSeconds = TimeUnit.HOURS.toSeconds(3);
        }
        //刷新 Redis 登录态有效期
        redisTemplate.expire(userLoginKey, ttlSeconds, TimeUnit.SECONDS);
        //刷新 Cookie 有效期，使浏览器端与服务端登录态保持同步
        Cookie refreshCookie = new Cookie(HttpHeaderFieldConstant.COOKIE_NAME_Authorization, token);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(cookieMaxAge);
        refreshCookie.setAttribute("SameSite", "Lax");
        response.addCookie(refreshCookie);
        log.info("滑动续期成功 -> 登录态有效期延长至 {} 秒", ttlSeconds);
    }

    /**
     * 从 Cookie 中提取 JWT Token
     * @param request  HttpServletRequest
     * @return  token 字符串，未找到则返回 null
     */
    private String extractTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (HttpHeaderFieldConstant.COOKIE_NAME_Authorization.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    /**
     * 清空浏览器认证 Cookie（将 maxAge 设为 0，使 Cookie 立即过期）
     * @param response HttpServletResponse
     */
    private void clearAuthCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(HttpHeaderFieldConstant.COOKIE_NAME_Authorization, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
        log.info("已清空浏览器认证 Cookie");
    }
}
