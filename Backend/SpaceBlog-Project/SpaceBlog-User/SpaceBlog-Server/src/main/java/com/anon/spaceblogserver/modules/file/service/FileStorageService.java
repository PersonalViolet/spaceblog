package com.anon.spaceblogserver.modules.file.service;



/**
 * 文件存储服务接口
 * 可切换impl实现不同的云存储
 */
public interface FileStorageService {

    /**
     * 从URL中提取OSS对象key
     * @param url   url
     * @return  对象 key
     */
    public String extractObjectKeyFromUrl(String url);


    /**
     * 云平台中实现根据ObjectKey删除文件
     * @param objectKey object key
     */
    public void deleteFile(String objectKey);
}
