package com.anon.spaceblogserver.modules.user.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 按消息类型分组的未读数量，由 Mapper 的 GROUP BY 查询直接映射
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageUnreadCountVO {

    /**
     * 消息类型
     */
    private String messageType;

    /**
     * 该类型的未读条数
     */
    private Long unreadCount;
}
