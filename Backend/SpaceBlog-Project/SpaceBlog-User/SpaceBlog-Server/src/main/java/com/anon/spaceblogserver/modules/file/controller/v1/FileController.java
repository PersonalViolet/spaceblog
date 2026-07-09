package com.anon.spaceblogserver.modules.file.controller.v1;


import com.anon.common.constant.ApiPrefixConstant;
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


    @PostMapping("/uploadfile")
    public AjaxResult uploadFile(MultipartFile file) {
        String url = fileService.uploadFile(file);
        return AjaxResult.success(url);
    }


    //TODO 用户主动选路径很危险，要固定路径。保存文章新方案直接另一个接口得了省事。
    @PostMapping("/upload/image")
    public AjaxResult uploadImage(String relativePath, MultipartFile file) {
        Long currentUserId = userReadApi.getCurrentUserId();
//        if (currentU)
//        String url = fileService.uploadImage(file, relativePath);
//        return AjaxResult.success(url);
        return null;
    }
}
