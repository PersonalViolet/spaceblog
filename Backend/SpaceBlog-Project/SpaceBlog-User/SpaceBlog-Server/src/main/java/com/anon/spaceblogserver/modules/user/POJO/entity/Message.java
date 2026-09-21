package com.anon.spaceblogserver.modules.user.POJO.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("x_user_message")
public class Message {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 消息归属的用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 发送消息的用户ID，-1表示系统消息
     */
    @TableField("sender_id")
    private Long senderId;

    @TableField("is_read")
    private Integer isRead;

    /**
     * 消息类型
     */
    @TableField("message_type")
    private String messageType;

    /**
     * 关联目标类型
     */
    @TableField("target_type")
    private String targetType;

    /**
     * 消息关联的目标ID
     */
    @TableField("target_id")
    private Long targetId;

    /**
     * 消息标题
     */
    @TableField("title")
    private String title;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 扩展字段，存储各类型特有数据（JSON）
     */
    @TableField("extra")
    private String extra;

    /**
     * 创建时间（UTC）
     */
    @TableField("create_time")
    private Instant createTime;

    /**
     * 更新时间（UTC）
     */
    @TableField("update_time")
    private Instant updateTime;
}
