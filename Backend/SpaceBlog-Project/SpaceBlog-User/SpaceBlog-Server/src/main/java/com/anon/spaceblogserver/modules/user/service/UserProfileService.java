package com.anon.spaceblogserver.modules.user.service;

import com.anon.spaceblogserver.modules.search.POJO.DTO.UserSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.UserSearchResultVO;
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

    /**
     * 搜索用户：支持按 ID 精准查询或按用户名模糊查询
     * @param queryDTO 搜索参数
     * @return 搜索结果（含分页）
     */
    UserSearchResultVO searchUsers(UserSearchQueryDTO queryDTO);
}