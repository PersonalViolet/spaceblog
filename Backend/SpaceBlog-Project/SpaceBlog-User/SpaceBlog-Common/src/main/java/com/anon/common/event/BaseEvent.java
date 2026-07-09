package com.anon.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseEvent<T> {

    /**
     * 全局唯一事件ID(UUID)
     */
    private String eventId;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 事件发生时间
     */
    private Instant timestamp;

    /**
     * 事件版本号（用于事件版本控制）
     */
    private Integer version;

    /**
     * 链路追踪 ID,方便日志查询
     */
    private String traceId;

    /**
     * 事件来源（如服务名称或模块名称）
     */
    private String source;

    /**
     * 事件数据载荷
     */
    private T data;
}
