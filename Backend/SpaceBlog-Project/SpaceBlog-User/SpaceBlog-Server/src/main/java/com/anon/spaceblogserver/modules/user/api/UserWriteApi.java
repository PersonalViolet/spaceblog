package com.anon.spaceblogserver.modules.user.api;

import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.User;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;

import java.util.Set;


/**
 * 写操作接口
 */
public interface UserWriteApi {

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
     * 创建用户资料
     * @param userProfile 用户资料
     * @return  创建的行数
     */
    public int createUserProfile(UserProfile userProfile);
    
    /**
     * 更新用户资料
     * @param userProfile 用户资料
     * @return  更新的行数
     */
    public int updateUserProfile(UserProfile userProfile);
}
