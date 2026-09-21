package com.anon.spaceblogserver.modules.user.POJO.DTO;

import lombok.Data;

import java.util.List;

/**
 * 批量将消息置为已读的请求体
 */
@Data
public class MessageReadDTO {

    /**
     * 需要置为已读的消息ID列表
     * 不属于发起请求用户的消息会被忽略
     */
    private List<Long> messageIds;
}
