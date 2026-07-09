package com.anon.spaceblogserver.modules.user.service;

import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;

public interface UserProfileService {

    /**
     * 根据用户ID查询用户资料
     * @param userId 用户ID
     * @return 用户资料VO
     */
    UserProfileVO getUserProfileByUserId(Long userId);

    /**
     * 更新用户资料
     * @param userProfile 用户资料
     * @return 影响行数
     */
    int updateUserProfile(UserProfile userProfile);

    /**
     * 创建用户资料
     * @param userProfile 用户资料
     * @return  创建的行数
     */
    int createUserProfile(UserProfile userProfile);

    /**
     * 根据用户ID得到用户头像Url
     * @param userId 用户ID
     */
    String getUserAvatarUrlByUserId(Long userId);


    /**
     * 根据用户ID获取用户名
     * @param userId 用户ID
     * @return 用户名
     */
    String getUsernameByUserId(Long userId);
}