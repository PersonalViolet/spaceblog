package com.anon.spaceblogserver.modules.user.service.impl;

import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;
import com.anon.spaceblogserver.modules.user.mapper.UserProfileMapper;
import com.anon.spaceblogserver.modules.user.service.UserProfileService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    public UserProfileVO getUserProfileByUserId(Long userId) {
        UserProfile userProfile = userProfileMapper.selectByUserId(userId);
        if (userProfile == null) {
            return null;
        }

        // 将UserProfile转换为UserProfileVO
        UserProfileVO vo = new UserProfileVO();
        BeanUtils.copyProperties(userProfile, vo);
        
        // 设置userId字段（BeanUtils不会自动复制userId，因为UserProfile中是userId，UserProfileVO中也是userId）
        vo.setUserId(userProfile.getUserId());
        
        return vo;
    }

    @Override
    public int updateUserProfile(UserProfile userProfile) {
        return userProfileMapper.updateByUserId(userProfile);
    }


    @Override
    public int createUserProfile(UserProfile userProfile) {
        return userProfileMapper.insertUserProfile(userProfile);
    }

    @Override
    public String getUserAvatarUrlByUserId(Long userId) {
        return userProfileMapper.selectAvatarUrlByUserId(userId);
    }

    @Override
    public String getUsernameByUserId(Long userId) {
        return userProfileMapper.selectUsernameByUserId(userId);
    }
}