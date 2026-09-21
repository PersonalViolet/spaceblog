package com.anon.spaceblogserver.modules.user.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 未读消息数量 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnreadCountVO {

    /**
     * 未读消息总数
     */
    private Long total;

    /**
     * 各消息类型的未读数量，key 为消息类型，value 为未读条数
     * 指定 messageType 查询时只包含该类型；未指定时包含全部已知消息类型（无未读的类型为 0）
     */
    private Map<String, Long> counts = new LinkedHashMap<>();
}
