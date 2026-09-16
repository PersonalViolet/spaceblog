package com.anon.spaceblogserver.modules.user.service.impl;

import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.mapper.UserMessageMapper;
import com.anon.spaceblogserver.modules.user.service.UserMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserMessageServiceImpl implements UserMessageService {

    @Autowired
    private UserMessageMapper userMessageMapper;

    @Override
    public Boolean sendMessage(Message message) {
        int insert = userMessageMapper.insert(message);
        if (insert <= 0) {
            log.error("发送消息失败，消息ID：{}", message.getId());
            return Boolean.FALSE;
        }
        log.info("发送消息成功，消息ID：{}", message.getId());
        return Boolean.TRUE;
    }

    @Override
    public Boolean sendMessage(Long userId, Long senderId, Message message) {
        message.setSenderId(senderId);
        message.setUserId(userId);
        return sendMessage(message);
    }

    @Override
    public Boolean deleteMessage(Long messageId) {
        int delete = userMessageMapper.deleteById(messageId);
        if (delete <= 0) {
            log.error("删除消息失败，消息ID：{}", messageId);
            return Boolean.FALSE;
        }
        log.info("删除消息成功，消息ID：{}", messageId);
        return Boolean.TRUE;
    }
}
