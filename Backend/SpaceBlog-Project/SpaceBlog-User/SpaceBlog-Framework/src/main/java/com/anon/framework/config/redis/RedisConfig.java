package com.anon.framework.config.redis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;


@Slf4j
@Configuration
public class RedisConfig {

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
}
