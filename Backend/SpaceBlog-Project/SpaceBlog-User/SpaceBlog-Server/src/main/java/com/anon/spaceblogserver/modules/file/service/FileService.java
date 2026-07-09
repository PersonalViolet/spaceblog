package com.anon.spaceblogserver.modules.file.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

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

    /**
     * 上传图片
     * 添加了图片类型检查(包含后缀和文件真实类型)
     * @param file 文件
     * @return 文件路径
     */
    public String uploadImage(MultipartFile file);

    /**
     * 上传图片
     * 添加了图片类型检查(包含后缀和文件真实类型)
     * 能指定存储的相对路径
     * @param file 文件
     * @return url路径
     */
    public String uploadImage(MultipartFile file,String relativePath);


    /**
     * 检查文件类型
     * @param file 文件
     * @param allowedTypes 允许的文件类型
     * @return true:允许 false:不允许
     */
    public boolean checkFileType(MultipartFile file, String... allowedTypes);

}
