package com.anon.spaceblogserver.modules.auth.service;

import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.VO.UserLoginVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

public interface AuthService {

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
     * @return  返回UserLoginVO
     */
    public UserLoginVO login(UserLoginDTO userLoginDTO);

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
     * 登出功能
     */
    public void logout();
}
