package com.anon.spaceblogserver.modules.tag.POJO.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tag {

    private Long id;

    /**
     * 规范化后的标签标识，用于唯一判断
     */
    private String slug;

    /**
     * 该标签被关联次数
     */
    private Integer count;

    /**
     * 标签状态：0 审核中，1 可见，-1 不可见
     */
    private Integer status;

    /**
     * 后台创建人
     */
    private Long adminCreateBy;

    /**
     * 用户端创建人
     */
    private Long userCreateBy;

    /**
     * 创建时间
     */
    private Instant createTime;
}
