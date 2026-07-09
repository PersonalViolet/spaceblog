package com.anon.spaceblogserver.modules.auth.controller.v1;


import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.VO.UserLoginVO;
import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.auth.service.AuthService;
import com.anon.spaceblogserver.modules.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

//TODO x_user表更改了，所以登录\注册接口需要修改,把一些原本在x_user表中的属性移动到x_user_profile表中
@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.AUTH + VersionConstant.V1)
public class AuthController extends BaseController {


    @Autowired
    private AuthService authService;

    /**
     * 登录
     * @param userLoginDTO 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(UserLoginDTO userLoginDTO) {
        log.info("进入请求/user/login -> {}",userLoginDTO);
//        UserLoginVO userLoginVO = userService.login(userLoginDTO);
        UserLoginVO userLoginVO = authService.login(userLoginDTO);
        log.info("返回结果/user/login -> {}",userLoginVO);
        return success(userLoginVO);
    }

    @PostMapping(value = "/register",consumes = "multipart/form-data")
    public AjaxResult register(@RequestPart("userRegisterDtoJson") String userRegisterDtoJson, @RequestPart(value = "file",required = false) MultipartFile file){
        log.info("进入请求/user/register -> {}",userRegisterDtoJson);
        log.info("进入请求/user/register -> {}",file);
        UserRegisterDTO userRegisterDTO = JSON.parseObject(userRegisterDtoJson, UserRegisterDTO.class);
        authService.register(userRegisterDTO,file);
        return success();
    }

    @DeleteMapping("/logout")
    public AjaxResult logout(){
        log.info("进入请求/user/logout");
        authService.logout();
        return success("登出成功");
    }



}
