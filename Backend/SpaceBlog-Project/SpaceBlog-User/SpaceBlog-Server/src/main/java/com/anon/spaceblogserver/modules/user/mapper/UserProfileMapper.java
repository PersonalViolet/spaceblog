package com.anon.spaceblogserver.modules.user.mapper;

import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserProfileMapper {

    /**
     * 根据用户ID查询用户资料
     * @param userId 用户ID
     * @return 用户资料
     */
    UserProfile selectByUserId(@Param("userId") Long userId);

    /**
     * 插入用户资料
     * @param userProfile 用户资料
     * @return 影响行数
     */
    int insertUserProfile(UserProfile userProfile);

    /**
     * 根据用户ID得到用户头像url
     * @param userId 用户ID
     * @return 用户头像url
     */
    @Select("SELECT avatar_url FROM x_user_profiles WHERE user_id = #{userId}")
    String selectAvatarUrlByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID更新用户头像url
     * @return 影响行数
     */
    int updateByUserId(UserProfile userProfile);


    @Select("SELECT username FROM x_user_profiles WHERE user_id = #{userId}")
    String selectUsernameByUserId(@Param("userId") Long userId);
}