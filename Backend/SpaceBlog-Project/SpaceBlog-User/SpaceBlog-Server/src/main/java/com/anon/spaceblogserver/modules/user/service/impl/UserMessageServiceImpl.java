package com.anon.spaceblogserver.modules.user.service.impl;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.user.POJO.DTO.MessageQueryDTO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageCursorPageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageUnreadCountVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.MessageVO;
import com.anon.spaceblogserver.modules.user.POJO.VO.UnreadCountVO;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.anon.spaceblogserver.modules.user.constants.UserMessageTypeConstant;
import com.anon.spaceblogserver.modules.user.constants.UserMessageValidationConstant;
import com.anon.spaceblogserver.modules.user.mapper.UserMessageMapper;
import com.anon.spaceblogserver.modules.user.service.UserMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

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

    @Override
    public Boolean deleteMessage(Long userId, Long messageId) {
        if (userId == null || messageId == null) {
            return Boolean.FALSE;
        }
        // SQL 中同时带上 user_id 条件，保证只能删除自己名下的消息
        int delete = userMessageMapper.deleteByIdAndUserId(userId, messageId);
        if (delete <= 0) {
            log.info("删除消息失败，消息不存在或不属于该用户，userId：{}，消息ID：{}", userId, messageId);
            return Boolean.FALSE;
        }
        log.info("删除消息成功，userId：{}，消息ID：{}", userId, messageId);
        return Boolean.TRUE;
    }

    @Override
    public MessageCursorPageVO<MessageVO> getMessages(Long userId, MessageQueryDTO queryDTO) {
        if (userId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "用户ID不能为空");
        }
        if (queryDTO == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求参数不能为空");
        }

        // messageType 为空表示查询全部消息类型
        String messageType = normalizeOptionalMessageType(queryDTO.getMessageType());
        int limit = normalizeLimit(queryDTO.getLimit());

        Long lastCreateTime = queryDTO.getLastCreateTime();
        Long lastId = queryDTO.getLastId();
        // 两个游标必须成对出现，否则翻页条件不完整，查询会静默退化成"永远返回第一页"，前端将陷入死循环
        if ((lastCreateTime == null) != (lastId == null)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "lastCreateTime 与 lastId 必须同时提供");
        }

        List<Message> messages = userMessageMapper.selectCursorPage(
                userId,
                messageType,
                lastCreateTime == null ? null : Instant.ofEpochMilli(lastCreateTime),
                lastId,
                limit);

        List<MessageVO> records = new ArrayList<>(messages.size());
        for (Message message : messages) {
            records.add(toMessageVO(message));
        }

        MessageCursorPageVO<MessageVO> page = new MessageCursorPageVO<>();
        page.setRecords(records);
        if (!records.isEmpty()) {
            // 以本页最后一条记录的 (createTime, id) 作为下一页游标
            MessageVO last = records.get(records.size() - 1);
            page.setLastCreateTime(last.getCreateTime());
            page.setLastId(last.getId());
        }

        log.info("查询用户消息列表，userId：{}，messageType：{}，limit：{}，返回条数：{}",
                userId, messageType == null ? "全部" : messageType, limit, records.size());
        return page;
    }

    @Override
    public Integer markAsRead(Long userId, List<Long> messageIds) {
        if (userId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "用户ID不能为空");
        }
        if (messageIds == null || messageIds.isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "messageIds 不能为空");
        }

        // 去重并剔除 null，避免 IN 子句中出现无效值
        Set<Long> distinctIds = new LinkedHashSet<>(messageIds);
        distinctIds.removeIf(Objects::isNull);
        if (distinctIds.isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "messageIds 不能为空");
        }
        if (distinctIds.size() > UserMessageValidationConstant.MAX_READ_BATCH_SIZE) {
            throw new ClientException(HttpStatus.BAD_REQUEST,
                    "单次最多标记 " + UserMessageValidationConstant.MAX_READ_BATCH_SIZE + " 条消息为已读");
        }

        // SQL 中的 user_id 条件保证只能操作自己的消息，不属于该用户的消息会被静默忽略
        int updated = userMessageMapper.markAsRead(userId, distinctIds);
        log.info("标记消息已读，userId：{}，请求条数：{}，实际更新条数：{}", userId, distinctIds.size(), updated);
        return updated;
    }

    @Override
    public UnreadCountVO getUnreadCount(Long userId, String messageType) {
        if (userId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "用户ID不能为空");
        }

        List<MessageUnreadCountVO> unreadRows = userMessageMapper.countUnreadGroupByType(userId);

        // 指定了消息类型：只返回该类型的未读数，即使为 0 也返回，便于前端直接取值
        if (StringUtils.isNotBlank(messageType)) {
            String normalizedType = normalizeOptionalMessageType(messageType);

            long unread = UserMessageValidationConstant.ZERO_UNREAD_COUNT;
            for (MessageUnreadCountVO row : unreadRows) {
                if (normalizedType.equals(row.getMessageType())) {
                    unread = row.getUnreadCount() == null
                            ? UserMessageValidationConstant.ZERO_UNREAD_COUNT
                            : row.getUnreadCount();
                    break;
                }
            }

            UnreadCountVO result = new UnreadCountVO();
            result.setTotal(unread);
            result.getCounts().put(normalizedType, unread);
            return result;
        }

        // 未指定消息类型：以全部已知类型为骨架（无未读的记为 0），再把数据库中实际出现的类型合并进来
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String knownType : UserMessageTypeConstant.ALL_TYPES) {
            counts.put(knownType, UserMessageValidationConstant.ZERO_UNREAD_COUNT);
        }

        long total = UserMessageValidationConstant.ZERO_UNREAD_COUNT;
        for (MessageUnreadCountVO row : unreadRows) {
            long unread = row.getUnreadCount() == null
                    ? UserMessageValidationConstant.ZERO_UNREAD_COUNT
                    : row.getUnreadCount();
            counts.put(row.getMessageType(), unread);
            total += unread;
        }

        UnreadCountVO result = new UnreadCountVO();
        result.setTotal(total);
        result.setCounts(counts);
        return result;
    }

    /**
     * 实体转 VO，createTime 由 Instant 转为毫秒时间戳，便于前端直接作为下一页游标回传
     */
    private MessageVO toMessageVO(Message message) {
        MessageVO vo = new MessageVO();
        vo.setId(message.getId());
        vo.setSenderId(message.getSenderId());
        vo.setIsRead(message.getIsRead());
        vo.setMessageType(message.getMessageType());
        vo.setTargetType(message.getTargetType());
        vo.setTargetId(message.getTargetId());
        vo.setTitle(message.getTitle());
        vo.setContent(message.getContent());
        vo.setExtra(message.getExtra());
        vo.setCreateTime(message.getCreateTime() == null ? null : message.getCreateTime().toEpochMilli());
        return vo;
    }

    /**
     * 校验并标准化消息类型，为空时返回 null 表示不限制类型
     *
     * @param messageType 原始消息类型
     * @return 去除首尾空白后的消息类型；入参为空时返回 null
     * @throws ClientException 传了消息类型但不在 UserMessageTypeConstant 声明的范围内
     */
    private String normalizeOptionalMessageType(String messageType) {
        if (StringUtils.isBlank(messageType)) {
            return null;
        }
        String normalizedType = messageType.trim();
        if (!UserMessageTypeConstant.isValid(normalizedType)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "不支持的消息类型: " + messageType);
        }
        return normalizedType;
    }

    /**
     * 标准化分页条数，默认 10，上限 50
     */
    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return UserMessageValidationConstant.DEFAULT_LIMIT;
        }
        return Math.min(limit, UserMessageValidationConstant.MAX_LIMIT);
    }
}
