package com.anon.spaceblogserver.modules.user.api.impl;

import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.api.UserApi;
import com.anon.spaceblogserver.modules.user.service.UserMessageService;
import com.anon.spaceblogserver.modules.user.service.UserProfileService;
import com.anon.spaceblogserver.modules.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserApiImpl implements UserApi {

    //WriteApi

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private UserMessageService userMessageService;

    @Override
    public List<Role> selectRolesByUserId(Long userId) {
        return userService.selectRolesByUserId(userId);
    }


    @Override
    public Long createDefaultNewUser(UserRegisterDTO userRegisterDTO) {
        return userService.createDefaultNewUser(userRegisterDTO);
    }

    @Override
    public Long insertSingleUser(User user, Set<String> roleCode) {
        return userService.insertSingleUser(user,roleCode);
    }

    @Override
    public int updateUser(User user) {
        return userService.updateUser(user);
    }

    @Override
    public int updateUserWithVersion(User user) {
        return userService.updateUserWithVersion(user);
    }

    @Override
    public int createUserProfile(UserProfile userProfile) {
        return userProfileService.createUserProfile(userProfile);
    }

    @Override
    public int updateUserProfile(UserProfile userProfile) {
        return userProfileService.updateUserProfile(userProfile);
    }

    @Override
    public Boolean sendMessage(Message message) {
        return userMessageService.sendMessage(message);
    }

    @Override
    public Boolean sendMessage(Long userId, Long senderId, Message message) {
        return userMessageService.sendMessage(userId,senderId,message);
    }

    @Override
    public Boolean deleteMessage(Long messageId) {
        return userMessageService.deleteMessage(messageId);
    }

    //-------------------------------------------------------

    //readApi

    @Override
    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds) {
        return userService.selectPermissionsByRoleIds(roleIds);
    }

    @Override
    public User getUserByAccount(String account) {
        return userService.getUserByAccount(account);
    }

    @Override
    public String getUserFilePath() {
        return userService.getUserFilePath();
    }

    @Override
    public String getUserAvatarFilePath() {
        return userService.getUserAvatarFilePath();
    }


    @Override
    public UserProfileVO getUserProfileByUserId(Long userId) {
        return userProfileService.getUserProfileByUserId(userId);
    }

    @Override
    public String getUserAvatarUrlByUserId(Long userId) {
        return userProfileService.getUserAvatarUrlByUserId(userId);
    }

    @Override
    public String getUsernameByUserId(Long userId) {
        return userProfileService.getUsernameByUserId(userId);
    }

    @Override
    public Long getCurrentUserId() {
        return userService.getCurrentUserId();
    }

    @Override
    public Integer getUserStatusByUserId(Long userId) {
        return userService.getUserStatusByUserId(userId);
    }


}
