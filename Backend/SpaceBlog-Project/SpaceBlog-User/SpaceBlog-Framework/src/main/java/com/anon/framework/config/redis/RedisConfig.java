package com.anon.framework.config.redis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;


@Slf4j
@Configuration
public class RedisConfig {

    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private int port;

    @Value("${spring.data.redis.password:}")
    private String password;

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        // 1. 创建 RedisTemplate 实例
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(factory);

        // 2. 配置 Key 的序列化方式：String 序列化（避免 Key 乱码）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringSerializer);
        redisTemplate.setHashKeySerializer(stringSerializer); // Hash 类型的 Key 也用 String 序列化

        // 3. 配置 Value 的序列化方式：String 序列化（存储纯字符串，如 JSON）
        redisTemplate.setValueSerializer(stringSerializer);
        redisTemplate.setHashValueSerializer(stringSerializer); // Hash 类型的 Value 也用 String 序列化

        // 4. 初始化 RedisTemplate
        redisTemplate.afterPropertiesSet();
        log.info("factory配置信息 :{}",factory);
        return redisTemplate;
    }

    /**
     * 注册码专用 RedisTemplate：指向管端后台使用的 db 8，
     * 用于读取管端生成的注册码（key 前缀 register:code:）。
     * 校验注册码仅依赖 key 是否存在，不读取 value，故两端 value 序列化差异不影响。
     *
     * @return 指向 db 8 的 RedisTemplate
     */
    @Bean("registerCodeRedisTemplate")
    public RedisTemplate<String, Object> registerCodeRedisTemplate() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
        config.setDatabase(8);
        // Redis 容器启用 requirepass，必须带密码连接（本地无密码时 password 为空，传 null 跳过认证）
        config.setPassword(password == null || password.isEmpty() ? null : password);
        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.afterPropertiesSet();

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(stringSerializer);
        template.setHashValueSerializer(stringSerializer);
        template.afterPropertiesSet();
        log.info("注册码专用 RedisTemplate 初始化完成 -> db: 8, host: {}, port: {}", host, port);
        return template;
    }
}
