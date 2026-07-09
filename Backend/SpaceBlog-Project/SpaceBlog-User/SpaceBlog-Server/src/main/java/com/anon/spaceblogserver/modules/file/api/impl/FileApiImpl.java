package com.anon.spaceblogserver.modules.file.api.impl;

import com.anon.spaceblogserver.modules.file.api.FileApi;
import com.anon.spaceblogserver.modules.file.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileApiImpl implements FileApi {
    @Autowired
    private FileService fileService;


    /**
     * 检查文件类型
     * @param file 文件
     * @param allowedTypes 允许的文件类型
     * @return true:允许 false:不允许
     */
    @Override
    public boolean checkFileType(MultipartFile file, String... allowedTypes) {
        return fileService.checkFileType(file, allowedTypes);
    }

    /**
     * 上传图片
     * @param file 文件
     * @return 文件路径
     */
    @Override
    public String uploadImage(MultipartFile file) {
        return fileService.uploadImage(file);
    }

    /**
     * 上传图片
     * 能指定存储的相对路径
     * @param file 文件
     * @return url路径
     */
    @Override
    public String uploadImage(MultipartFile file, String relativePath) {
        return fileService.uploadImage(file,relativePath);
    }

    @Override
    public String uploadFile(MultipartFile file) {
        return fileService.uploadFile(file);
    }

    @Override
    public String uploadFile(MultipartFile file, String relativePath) {
        return fileService.uploadFile(file,relativePath);
    }
}
