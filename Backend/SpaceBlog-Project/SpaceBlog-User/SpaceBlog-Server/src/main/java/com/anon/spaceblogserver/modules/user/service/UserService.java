package com.anon.spaceblogserver.modules.user.service;


import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.common.POJO.VO.UserLoginVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

public interface UserService {

    /**
     * 根据唯一account查询用户
     * @return  返回用户
     */
    public User getUserByAccount(String account);


    /**
     * 通过用户ID查询角色列表
     * (查询到的角色是启用状态)
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<Role> selectRolesByUserId(Long userId);

    /**
     * 弃用,迁移到Auth模块
     * 登录功能的实现
     * @param userLoginDTO  包含account,password,remember
     * @return  返回UserLoginVO
     */
    @Deprecated
    public UserLoginVO login(UserLoginDTO userLoginDTO);

    /**
     * 弃用,迁移到Auth模块
     * 注册功能的实现
     * @param userRegisterDTO  包含account,username,password,avatar,email,registerKey
     */
    @Deprecated
    public void register(UserRegisterDTO userRegisterDTO);


    /**
     *
     * 创建新用户,分配默认角色和权限
     * @param userRegisterDTO   用户提交的注册信息
     * @return  返回新用户ID
     */
    public Long createDefaultNewUser(UserRegisterDTO userRegisterDTO);


    /**
     * 插入单个用户,并关联角色
     * @param user  插入的用户
     * @param roleCode  要关联的角色编码
     * @return  插入的用户ID
     */
    public Long insertSingleUser(User user, Set<String> roleCode);


    /**
     * 更新用户头像
     * 仅支持登录状态的用户
     * 目前支持jpg,png格式
     * @param file  img文件
     * @return  url路径
     */
    public String updateAvatar(MultipartFile file);


    /**
     * 通过角色ID集合查询权限列表(启用状态的权限)
     * @param roleIds 角色ID集合
     * @return 权限集合
     */
    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds);


    /**
     * 更新用户信息
     * @param user  用户信息
     * @return  更新数量
     */
    public int updateUser(User user);

    /**
     * 带乐观锁的更新用户信息
     * @param user  用户信息
     * @return  更新数量
     */
    public int updateUserWithVersion(User user);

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
     * 获取当前用户ID
     * 若返回null,代表当前用户未登录或获取用户ID失败
     * @return 当前用户ID
     */
    public Long getCurrentUserId();


    /**
     * 获取用户状态
     * @param userId    用户ID
     * @return  1 -> 启用，0 -> 停用，null -> 未找到
     */
    Integer getUserStatusByUserId(Long userId);
}
