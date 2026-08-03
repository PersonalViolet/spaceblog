package com.anon.spaceblogserver.modules.user.api;


import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;

import java.util.List;
import java.util.Set;

/**
 * 只读操作的接口
 */
public interface UserReadApi {


    /**
     * 通过用户ID查询角色列表
     * (查询到的角色是启用状态)
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<Role> selectRolesByUserId(Long userId);


    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds);


    /**
     * 根据唯一account查询用户
     * @return  返回用户
     */
    public User getUserByAccount(String account);

    /**
     * 获取当前用户在OSS里的文件夹路径
     * @return  返回路径
     */
    public String getUserFilePath();

    /**
     * 获取当前用户在OSS里的头像文件夹路径
     * @return 头像所在的文件夹路径
     */
    public String getUserAvatarFilePath();


    /**
     * 根据用户ID获取用户基本信息
     * @param userId 用户ID
     * @return 用户基本信息
     */
    public UserProfileVO getUserProfileByUserId(Long userId);

    /**
     * 根据用户ID得到用户头像url
     * @param userId 用户ID
     * @return 用户头像url
     */
    public String getUserAvatarUrlByUserId(Long userId);

    /**
     * 根据用户ID获取用户名
     * @param userId 用户ID
     * @return 用户名
     */
    String getUsernameByUserId(Long userId);

    /**
     * 获取当前用户ID
     * 若返回null,代表当前用户未登录或获取用户ID失败
     * @return 当前用户ID
     */
    public Long getCurrentUserId();

    /**
     * 获取用户状态
     * @param userId 用户ID
     * @return 1 -> 启用，0 -> 停用，null -> 未找到
     */
    public Integer getUserStatusByUserId(Long userId);
}
