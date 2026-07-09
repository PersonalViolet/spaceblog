package com.anon.spaceblogserver.modules.file.api;

import org.springframework.web.multipart.MultipartFile;

public interface FileReadApi {

    /**
     * 检查文件类型
     * @param file 文件
     * @param allowedTypes 允许的文件类型
     * @return true:允许 false:不允许
     */
    public boolean checkFileType(MultipartFile file, String... allowedTypes);
}
