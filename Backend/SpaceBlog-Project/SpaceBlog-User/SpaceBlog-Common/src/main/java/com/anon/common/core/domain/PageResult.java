package com.anon.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


//分页结果,封装后AjaxResult的data 字段
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    //总数
    private Long total;

    // 数据
    private List<T> records;
}
