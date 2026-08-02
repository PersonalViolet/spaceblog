package com.anon.common.config.oss;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 配置属性
 *
 * @author anon
 */
@Component
@ConfigurationProperties(prefix = "aliyun-oss")
public class AliyunOssProperties
{
    /** Bucket 名称 */
    private String bucketName;

    /** OSS 地域节点（如 oss-cn-beijing.aliyuncs.com） */
    private String endpoint;

    /** AccessKey ID */
    private String accessKey;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** 访问域名（可选，以 / 结尾，如 https://bucket.oss-cn-beijing.aliyuncs.com/） */
    private String domain;

    public String getBucketName()
    {
        return bucketName;
    }

    public void setBucketName(String bucketName)
    {
        this.bucketName = bucketName;
    }

    public String getEndpoint()
    {
        return endpoint;
    }

    public void setEndpoint(String endpoint)
    {
        this.endpoint = endpoint;
    }

    public String getAccessKey()
    {
        return accessKey;
    }

    public void setAccessKey(String accessKey)
    {
        this.accessKey = accessKey;
    }

    public String getAccessKeySecret()
    {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret)
    {
        this.accessKeySecret = accessKeySecret;
    }

    public String getDomain()
    {
        return domain;
    }

    public void setDomain(String domain)
    {
        this.domain = domain;
    }
}
