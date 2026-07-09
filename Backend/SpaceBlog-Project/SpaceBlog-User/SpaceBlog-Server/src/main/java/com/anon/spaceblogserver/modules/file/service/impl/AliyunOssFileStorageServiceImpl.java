package com.anon.spaceblogserver.modules.file.service.impl;

import com.aliyun.oss.OSS;
import com.anon.framework.config.oss.aliyun.AliyunOssProperties;
import com.anon.spaceblogserver.modules.file.exception.DeleteOssFileException;
import com.anon.spaceblogserver.modules.file.exception.ExtractObjectKeyErrorException;
import com.anon.spaceblogserver.modules.file.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URL;

/**
 * 阿里云OSS文件存储服务实现类
 */
@Service
public class AliyunOssFileStorageServiceImpl implements FileStorageService {

    //TODO 生产环境必须换成从环境变量中获取
    @Autowired
    private AliyunOssProperties aliyunOssProperties;

    @Autowired
    private OSS ossClient;


    /**
     * 从URL中提取OSS对象key
     * @param url   url
     * @return
     */
    @Override
    public String extractObjectKeyFromUrl(String url) {
        // 实现从完整URL提取OSS对象key的逻辑
        // 例如：从 https://bucket-name.oss-cn-hangzhou.aliyuncs.com/avatar/xxx.jpg
        // 提取 avatar/xxx.jpg
        try {
            URL urlObj = new URL(url);
            String path = urlObj.getPath();
            return path.substring(1); // 移除开头的斜杠
        } catch (Exception e) {
            throw new ExtractObjectKeyErrorException("无法解析头像URL: " + url, e);
        }
    }

    /**
     * 根据对象key删除OSS文件
     * @param objectKey 对象key
     */
    @Override
    public void deleteFile(String objectKey) {
        try {
            ossClient.deleteObject(aliyunOssProperties.getBucketName(), objectKey);
        } catch (Exception e) {
            throw new DeleteOssFileException("删除OSS文件失败: " + objectKey, e);
        }
    }
}
