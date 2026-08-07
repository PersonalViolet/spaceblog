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

        if (token == null || token.isEmpty() || token.equals("undefined")){
            log.info("未携带令牌,放行 :{}",requestURI);
            filterChain.doFilter(request,response);
            return;
        }

        log.info("获取到的令牌 -> {}",token);

        // 解析 Token（处理过期、无效等异常）
        Claims claims;
        try {
            claims = JwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            log.info("令牌已过期,放行 :{}", requestURI);
            filterChain.doFilter(request, response);
            return;
        } catch (JwtException e) {
            log.info("令牌无效,放行 :{}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }
        log.info("令牌解析出来的数据 -> {}",claims);
        Integer id = (Integer)claims.get("userId");
        log.info("获取令牌中存储的id -> {}",id);
        String userLoginKey = RedisKeyConstants.USER_LOGIN + id;
        Object redisObject = redisTemplate.opsForValue().get(userLoginKey);
        //脑残IDEA，redisObject == null 有可能为null，但就是提示错误
        if (redisObject == null){
            log.info("令牌解析失败,放行 :{}",requestURI);
            filterChain.doFilter(request,response);
            return;
        }

        String redisUser = redisObject.toString();
        log.info("根据键(id)从redis获取到的值 -> {}",redisUser);
        if (redisUser == null || redisUser.isEmpty()){
            log.info("令牌解析失败,放行 :{}",requestURI);
            filterChain.doFilter(request, response);
            return;
        }
        MyUserDetails myUserDetails = JSON.parseObject(redisUser, MyUserDetails.class);
        //将用户信息存放在SecurityContextHolder.getContext()，后面的过滤器就可以获得用户信息了。这表明当前这个用户是登录过的，后续的拦截器就不用再拦截了
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken=new UsernamePasswordAuthenticationToken(myUserDetails,null,myUserDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        filterChain.doFilter(request,response);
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
}
