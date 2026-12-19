package com.anon.spaceblogserver.modules.auth.service;

import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.spaceblogserver.modules.auth.POJO.ChangePasswordDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.VO.UserInfoVO;
import com.anon.common.POJO.VO.UserLoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AuthService {

    void changePassword(ChangePasswordDTO dto, HttpServletResponse response);

//    /**
//     * 通过角色ID集合查询权限列表(启用状态的权限)
//     * 查询到的权限不会重复
//     * @param roleIds   角色ID集合
//     * @return  权限集合
//     */
//    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds);


    /**
     * 登录功能的实现
     * @param userLoginDTO  包含account,password,remember
     * @param response      HttpServletResponse，用于设置 HttpOnly Cookie
     * @return  返回UserLoginVO
     */
    public UserLoginVO login(UserLoginDTO userLoginDTO, HttpServletResponse response);

    /**
     * 注册功能的实现
     * @param userRegisterDTO  包含account,username,password,avatar,email,registerKey
     */
    public void register(UserRegisterDTO userRegisterDTO,MultipartFile file);


    /**
     * 检查用户注册信息中的空格
     * 若包含空格,则抛出异常
     * 不检查是否为null
     * @param dto  用户注册信息
     */
    public void checkForUserRegisterDTOSpaces(UserRegisterDTO dto);
//    public int createDefaultNewUser(UserRegisterDTO userRegisterDTO);

    /**
     * 上传用户头像
     * @param file  用户头像文件
     * @param userId  用户id
     * @return  头像url
     */
    public String uploadAvatar(MultipartFile file, Long userId);

    /**
     * 登出功能（仅登出当前设备，不影响其他设备的登录态）
     * @param request   HttpServletRequest，用于提取当前设备的 token
     * @param response  HttpServletResponse，用于清除 Cookie
     */
    public void logout(HttpServletRequest request, HttpServletResponse response);

    /**
     * 检查当前用户认证状态
     * @return  true:已认证, false:未认证
     */
    Boolean check();

}
