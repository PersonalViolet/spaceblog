package com.anon.common.config.oss;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云 OSS 客户端配置
 *
 * @author anon
 */
@Configuration
public class AliyunOssConfig
{
    /**
     * 创建 OSS 客户端（仅当配置了 aliyun-oss.endpoint 时才创建）
     */
    @Bean
    @ConditionalOnProperty(prefix = "aliyun-oss", name = "endpoint")
    public OSS ossClient(AliyunOssProperties aliyunOssProperties)
    {
        return new OSSClientBuilder().build(aliyunOssProperties.getEndpoint(),
                aliyunOssProperties.getAccessKey(), aliyunOssProperties.getAccessKeySecret());
    }
}
