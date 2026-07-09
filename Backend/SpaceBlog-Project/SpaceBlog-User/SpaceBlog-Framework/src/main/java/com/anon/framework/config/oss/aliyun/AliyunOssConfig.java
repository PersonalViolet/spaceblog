package com.anon.framework.config.oss.aliyun;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AliyunOssConfig {


    //TODO 生产环境必须换成从环境变量中获取
    @Bean
    public OSS ossClient(AliyunOssProperties aliyunOssProperties){
        // 创建OSSClient实例,偷懒了,继续用被Deprecated的方法
        return new OSSClient(aliyunOssProperties.getEndpoint(), aliyunOssProperties.getAccessKey(), aliyunOssProperties.getAccessKeySecret());
    }
}
