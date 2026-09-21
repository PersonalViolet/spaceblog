package com.anon.spaceblogserver.modules.user.service;

import com.anon.spaceblogserver.modules.user.POJO.DTO.MessageQueryDTO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageCursorPageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.UnreadCountVO;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;

import java.util.List;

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
     * 删除消息（不做归属校验，仅供系统内部调用）
     * @param messageId 消息ID
     * @return 是否删除成功
     */
    Boolean deleteMessage(Long messageId);

    /**
     * 删除归属于指定用户的消息
     *
     * @param userId    消息归属的用户ID，必须与数据库中该消息的user_id一致才会删除
     * @param messageId 消息ID
     * @return true-删除成功，false-消息不存在或不属于该用户
     */
    Boolean deleteMessage(Long userId, Long messageId);

    /**
     * 查询用户自己的消息列表（按创建时间倒序的游标分页）
     *
     * @param userId   消息归属的用户ID
     * @param queryDTO 查询参数，messageType 为空时查询全部消息类型
     * @return 当前页记录及下一页游标
     */
    MessageCursorPageVO<MessageVO> getMessages(Long userId, MessageQueryDTO queryDTO);

    /**
     * 批量将归属于指定用户的消息置为已读
     * 不属于该用户的消息会被忽略，不会报错
     *
     * @param userId     消息归属的用户ID
     * @param messageIds 消息ID列表
     * @return 本次实际被置为已读的消息条数
     */
    Integer markAsRead(Long userId, List<Long> messageIds);

    /**
     * 统计用户的未读消息数量
     *
     * @param userId      消息归属的用户ID
     * @param messageType 消息类型，为空时统计全部消息类型
     * @return 未读总数及各类型未读数
     */
    UnreadCountVO getUnreadCount(Long userId, String messageType);
}
