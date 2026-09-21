package com.anon.spaceblogserver.modules.user.POJO.DTO;

import com.anon.spaceblogserver.modules.user.constants.UserMessageValidationConstant;
import lombok.Data;

/**
 * 查询用户消息列表的请求参数（游标分页，按创建时间倒序）
 */
@Data
public class MessageQueryDTO {

    /**
     * 消息类型（必传），取值见 UserMessageTypeConstant
     */
    private String messageType;

    /**
     * 上一页最后一条消息的创建时间（毫秒时间戳）
     * 与 lastId 必须同时提供或同时不提供
     */
    private Long lastCreateTime;

    /**
     * 上一页最后一条消息的主键
     * 与 lastCreateTime 必须同时提供或同时不提供
     */
    private Long lastId;

    /**
     * 返回记录数，默认 10，最大 50
     */
    private Integer limit = UserMessageValidationConstant.DEFAULT_LIMIT;
}
