package com.anon.spaceblogserver.modules.user.controller.v1;

import com.alibaba.fastjson.JSON;
import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.common.exception.ClientException;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.spaceblogserver.modules.user.POJO.DTO.MessageQueryDTO;
import com.anon.spaceblogserver.modules.user.POJO.DTO.MessageReadDTO;
import com.anon.spaceblogserver.modules.user.POJO.DTO.UserProfileDTO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageCursorPageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.UnreadCountVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;
import com.anon.spaceblogserver.modules.user.service.UserMessageService;
import com.anon.spaceblogserver.modules.user.service.UserProfileService;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.API + ApiPrefixConstant.USER + VersionConstant.V1)
public class UserController extends BaseController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private UserMessageService userMessageService;


    @PostMapping("/updateAvatar")
    public AjaxResult updateAvatar(MultipartFile file) {
        String Url = userService.updateAvatar(file);
        return AjaxResult.success(Url);
    }
    
    /**
     * 获取用户基本信息
     */
    @GetMapping(value = "/{userId}")
    public AjaxResult getUserProfile(@PathVariable("userId") Long userId) {
        log.info("进入请求 /api/user/v1/{}/ -> 获取用户基本信息", userId);
        
        // 获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = null;
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            currentUserId = userDetails.getUser().getId();
        }
        
        // 获取用户资料
        UserProfileVO userProfileVO = userProfileService.getUserProfileByUserId(userId);
        if (userProfileVO == null) {
            return AjaxResult.error("用户不存在");
        }

        // 判断是否为当前用户，如果不是，则将敏感信息设为"保密"
        if (currentUserId == null || !currentUserId.equals(userId)) {
            userProfileVO.setEmail("保密");
            userProfileVO.setAccount("保密");
        }

        return AjaxResult.success(userProfileVO);
    }
    
    /**
     * 修改用户基本信息
     */
    @PutMapping(value = "/{userId}", consumes = "multipart/form-data")
    public AjaxResult updateUserProfile(@PathVariable("userId") Long userId,
                                       @RequestPart("userProfileDTOJSON") String userProfileDTOJSON,
                                       @RequestParam(value = "avatar", required = false) MultipartFile avatar) {
        log.info("userId:{}, userProfileDTOJSON:{}",userId, userProfileDTOJSON);
        log.info("进入请求 /api/user/v1/{}/ -> 修改用户基本信息", userId);
        
        // 获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = null;
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            currentUserId = userDetails.getUser().getId();
        }
        
        // 验证是否为本人操作
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return AjaxResult.error(403, "只能修改自己的用户资料");
        }
        
        // 解析用户资料DTO
        UserProfileDTO userProfileDTO = JSON.parseObject(userProfileDTOJSON, UserProfileDTO.class);
        
        // 验证userId是否匹配
        if (!userId.equals(userProfileDTO.getUserId())) {
            return AjaxResult.error(400, "用户ID不匹配");
        }
        
        // 验证至少有一个字段不为null
        if (userProfileDTO.getUsername() == null && userProfileDTO.getIntro() == null) {
            return AjaxResult.error(400, "请求参数除userId外必须至少有一个不为null");
        }
        
        // 创建UserProfile实体
        UserProfile userProfile = new UserProfile();
        userProfile.setUserId(userId);
        userProfile.setUsername(userProfileDTO.getUsername());
        userProfile.setIntro(userProfileDTO.getIntro());
        
        // 如果上传了头像文件，需要更新头像URL
        if (avatar != null) {
            try {
                String avatarUrl = userService.updateAvatar(avatar);
                userProfile.setAvatarUrl(avatarUrl);
            } catch (Exception e) {
                return AjaxResult.error("头像上传失败：" + e.getMessage());
            }
        }
        
        // 更新用户资料
        int result = userProfileService.updateUserProfile(userProfile);
        
        if (result > 0) {
            return AjaxResult.success("success");
        } else {
            return AjaxResult.error("更新用户资料失败");
        }
    }

    /**
     * 获取用户自己的Messages内容（游标分页，按创建时间倒序）
     */
    @GetMapping(value = "/messages/{userId}")
    public AjaxResult getUserMessages(@PathVariable("userId") Long userId, MessageQueryDTO queryDTO) {
        log.info("进入请求 /api/user/v1/messages/{}/ -> 获取用户消息列表, messageType={}, limit={}, lastCreateTime={}, lastId={}",
                userId, queryDTO.getMessageType(), queryDTO.getLimit(),
                queryDTO.getLastCreateTime(), queryDTO.getLastId());

        requireSelf(userId);

        MessageCursorPageVO<MessageVO> page = userMessageService.getMessages(userId, queryDTO);

        return AjaxResult.success(page);
    }

    /**
     * 将传入的Messages置为已读
     */
    @PatchMapping(value = "/messages/{userId}/read", consumes = "application/json")
    public AjaxResult readUserMessages(@PathVariable("userId") Long userId,
                                       @RequestBody MessageReadDTO messageReadDTO) {
        log.info("进入请求 /api/user/v1/messages/{}/read -> 将消息置为已读", userId);

        requireSelf(userId);

        Integer updated = userMessageService.markAsRead(userId,
                messageReadDTO == null ? null : messageReadDTO.getMessageIds());

        return AjaxResult.success(updated);
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping(value = "/messages/{userId}/unread-count")
    public AjaxResult getUnreadMessageCount(@PathVariable("userId") Long userId,
                                            @RequestParam(value = "messageType", required = false) String messageType) {
        log.info("进入请求 /api/user/v1/messages/{}/unread-count -> 获取未读消息数量, messageType={}", userId, messageType);

        requireSelf(userId);

        UnreadCountVO unreadCountVO = userMessageService.getUnreadCount(userId, messageType);

        return AjaxResult.success(unreadCountVO);
    }

    /**
     * 删除用户MessagesBox里的指定Message
     */
    @DeleteMapping(value = "/messages/{userId}")
    public AjaxResult deleteUserMessage(@PathVariable("userId") Long userId,
                                        @RequestParam("messageId") Long messageId) {
        log.info("进入请求 /api/user/v1/messages/{} -> 删除消息, messageId={}", userId, messageId);

        requireSelf(userId);

        if (!Boolean.TRUE.equals(userMessageService.deleteMessage(userId, messageId))) {
            throw new ClientException(HttpStatus.NOT_FOUND, "消息不存在或无权删除");
        }

        return AjaxResult.success();
    }

    /**
     * 校验请求的操作对象是否为当前登录用户本人
     * 消息类接口的路径参数 userId 必须与登录用户一致
     *
     * @param userId 路径参数中的用户ID
     */
    private void requireSelf(Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        if (currentUserId == null) {
            throw new ClientException(HttpStatus.UNAUTHORIZED, "未登录或登录状态已失效");
        }
        if (!currentUserId.equals(userId)) {
            throw new ClientException(HttpStatus.FORBIDDEN, "只能操作自己的消息");
        }
    }

}
