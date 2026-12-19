package com.anon.spaceblogserver.modules.auth.controller.v1;


import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.spaceblogserver.modules.auth.POJO.ChangePasswordDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.VO.UserInfoVO;
import com.anon.common.POJO.VO.UserLoginVO;
import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
     * 认证成功后通过 HttpOnly Cookie 返回 JWT Token
     * @param userLoginDTO 登录信息
     * @param response     HttpServletResponse，用于设置 Cookie
     * @return 结果（含用户信息）
     */
    @PostMapping("/login")
    public AjaxResult login(UserLoginDTO userLoginDTO, HttpServletResponse response) {
        log.info("进入请求/user/login");
        UserLoginVO userLoginVO = authService.login(userLoginDTO, response);
        log.info("返回结果/user/login -> {}",userLoginVO);
        return success(userLoginVO);
    }

    @PostMapping(value = "/register",consumes = "multipart/form-data")
    public AjaxResult register(@RequestPart("userRegisterDtoJson") String userRegisterDtoJson, @RequestPart(value = "file",required = false) MultipartFile file){
        UserRegisterDTO userRegisterDTO = JSON.parseObject(userRegisterDtoJson, UserRegisterDTO.class);
        authService.register(userRegisterDTO,file);
        return success();
    }

    @PutMapping("/password")
    public AjaxResult changePassword(@RequestBody ChangePasswordDTO dto, HttpServletResponse response) {
        authService.changePassword(dto, response);
        return success("密码修改成功，请重新登录");
    }

    @DeleteMapping("/logout")
    public AjaxResult logout(HttpServletRequest request, HttpServletResponse response){
        log.info("进入请求/user/logout");
        authService.logout(request, response);
        return success("登出成功");
    }

    /**
     * 检查当前用户认证状态
     * 用于验证 Cookie 中的 Token 是否有效
     * @return 若已登录返回 success，若未登录返回 error
     */
    @GetMapping("/check")
    public AjaxResult check() {
        Boolean isAuthenticated = authService.check();
        if (isAuthenticated) {
            return success("操作成功");
        }
        return AjaxResult.error(HttpStatus.UNAUTHORIZED, "未登录");
    }

}
