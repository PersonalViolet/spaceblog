package com.anon.spaceblogserver.modules.user.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息游标分页 VO
 * 游标字段与请求参数 lastCreateTime / lastId 一一对应，前端取到后原样回传即可翻页
 *
 * @param <T> 记录类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageCursorPageVO<T> {

    /**
     * 下一页游标：本页最后一条消息的创建时间（毫秒时间戳）
     * 本页无记录时为 null
     */
    private Long lastCreateTime;

    /**
     * 下一页游标：本页最后一条消息的主键
     * 本页无记录时为 null
     */
    private Long lastId;

    /**
     * 当前页记录
     */
    private List<T> records = new ArrayList<>();
}
