package com.anon.spaceblogserver.modules.user.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 消息视图对象，用于收件箱列表展示
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageVO {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 发送消息的用户ID，-1 表示系统消息
     */
    private Long senderId;

    /**
     * 是否已读：0未读，1已读
     */
    private Integer isRead;

    /**
     * 消息类型
     */
    private String messageType;

    /**
     * 关联目标类型
     */
    private String targetType;

    /**
     * 消息关联的目标ID
     */
    private Long targetId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 扩展字段（JSON 字符串），存放各消息类型特有的数据，由前端按类型解析
     */
    private String extra;

    /**
     * 创建时间（毫秒时间戳），可直接作为下一页的 lastCreateTime 回传
     */
    private Long createTime;
}
