package com.anon.spaceblogserver.modules.user.service;

import com.anon.spaceblogserver.modules.user.POJO.entity.Message;

public interface UserMessageService {


    /**
     * 发送消息
     * @param message   消息内容
     */
    Boolean sendMessage(Message message);

    /**
     * 发送消息到指定用户的MessageBox
     * message中的userId和senderId属性会被参数userId, senderId覆盖
     * @param userId 接收消息的用户ID
     * @param senderId 发送消息的用户ID
     * @param message 消息内容
     */
    Boolean sendMessage(Long userId, Long senderId, Message message);

    /**
     * 删除消息
     * @param messageId 消息ID
     * @return 是否删除成功
     */
    Boolean deleteMessage(Long messageId);
}
