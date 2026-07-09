package com.anon.spaceblogserver.modules.tag.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagCursorPageVO<T> {

    /**
     * 下一页游标：创建时间（毫秒）
     */
    private Long createTime;

    /**
     * 下一页游标：点赞数
     */
    private Long likes;

    /**
     * 下一页游标：主键
     */
    private Long id;

    /**
     * 当前页记录
     */
    private List<T> records;
}
