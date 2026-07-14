package com.anon.spaceblogserver.modules.file.controller.v1;


import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.file.service.FileService;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ApiPrefixConstant.FILE + VersionConstant.V1)
public class FileController {

    @Autowired
    private UserReadApi userReadApi;

    @Autowired
    private FileService fileService;


    /**
     * 上传文件
     * @param file 文件
     * @return 文件路径
     */
    @PostMapping("/uploadfile")
    public AjaxResult uploadFile(MultipartFile file) {
        String url = fileService.uploadFile(file);
        return AjaxResult.success(url);
    }


    @PostMapping("/upload/image")
    public AjaxResult uploadImage(String relativePath, MultipartFile file) {
        /**
         * 1. 检查文件类型
         * 2. 检查用户是否登录
         * 3. 上传文件
         */

        Long currentUserId = userReadApi.getCurrentUserId();
        if (currentUserId == null){
            return AjaxResult.error(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        String url = fileService.uploadImage(file, relativePath);
        return AjaxResult.success(url);
    }
}
