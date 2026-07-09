package com.anon.framework.config.oss.aliyun;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "aliyun-oss")
@Data
public class AliyunOssProperties {

    // TODO 开发环境这样注入没问题,生产环境必须改用环境变量
    private String bucketName;
    private String endpoint;
    private String accessKey;
    private String accessKeySecret;
}
