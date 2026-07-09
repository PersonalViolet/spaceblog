package com.anon.spaceblogserver.modules.file.service.impl;

import cn.hutool.core.io.FileTypeUtil;
import com.anon.common.constant.FilePathConstants;
import com.anon.common.constant.FileTypeConstants;
import com.anon.spaceblogserver.modules.file.exception.UploadFileErrorException;
import com.anon.spaceblogserver.modules.file.exception.UploadImageErrorException;
import com.anon.spaceblogserver.modules.file.service.FileService;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URL;


@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private FileStorageService fileStorageService;


    /**
     * 上传文件
     * 能指定存储的相对路径
     * @param file 文件
     * @param relativePath 相对路径
     * @return url路径
     */
    @Override
    public String uploadFile(MultipartFile file,String relativePath) {
        // 如果relativePath为空，则使用默认路径
        String path = (relativePath != null) ? relativePath : FilePathConstants.DEFAULT_UPLOAD_FILE_PATH;
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath(path)
                .upload();
        if (fileInfo == null){
            throw new UploadFileErrorException("上传文件失败");
        }
        return fileInfo.getUrl();
    }


    /**
     * 上传文件
     * @param file 文件
     * @return url路径
     */
    @Override
    public String uploadFile(MultipartFile file) {
        return uploadFile(file, null);
    }

    @Override
    public String uploadImage(MultipartFile file) {
        return uploadImage(file,null);
    }
    @Override
    public String uploadImage(MultipartFile file, String relativePath) {
        // 如果relativePath为空，则使用默认路径
        String path = (relativePath != null) ? relativePath : FilePathConstants.DEFAULT_UPLOAD_IMAGE_PATH;
        if (!checkFileType(file, FileTypeConstants.IMAGE)){
            throw new UploadImageErrorException("上传图片类型错误");
        }
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath(path)
                .upload();
        if (fileInfo == null){
            throw new UploadImageErrorException("上传图片失败");
        }
        return fileInfo.getUrl();
    }

    /**
     * 检查文件类型
     * @param file 文件
     * @param allowedTypes 允许的类型
     * @return true表示文件类型合法，false表示文件类型不合法
     */
    @Override
    public boolean checkFileType(MultipartFile file, String... allowedTypes) {
        String fileName = file.getOriginalFilename();
        String filesuffix = fileName.substring(fileName.lastIndexOf(".") + 1);

        // 先判断文件后缀名是否合法
        boolean isValid = false;
        for (String allowedType : allowedTypes) {
            if (allowedType.equalsIgnoreCase(filesuffix)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            return false;
        }

        try {
            // 使用 Hutool 的 FileTypeUtil 检测真实文件类型
            String fileType = FileTypeUtil.getType(file.getInputStream());

            // 如果没有指定允许的类型，则默认允许所有类型
            if (allowedTypes == null || allowedTypes.length == 0) {
                return true;
            }

            // 检查文件类型是否在允许的类型列表中
            for (String type : allowedTypes) {
                if (type.equalsIgnoreCase(fileType)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }



}
