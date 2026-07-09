package com.anon.spaceblogserver.modules.file.api;

import org.springframework.web.multipart.MultipartFile;

public interface FileWriteApi {

    /**
     * 上传图片
     * @param file 文件
     * @return 文件路径
     */
    public String uploadImage(MultipartFile file);

    /**
     * 上传图片
     * 能指定存储的相对路径
     * @param file 文件
     * @return url路径
     */
    public String uploadImage(MultipartFile file,String relativePath);

    /**
     * 上传文件
     * @param file 文件
     * @return 文件路径
     */
    public String uploadFile(MultipartFile file);

    /**
     * 上传文件
     * 能指定存储的相对路径
     * @param file 文件
     * @return url路径
     */
    public String uploadFile(MultipartFile file,String relativePath);
}
