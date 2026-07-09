package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章查询DTO，用于接收文章查询接口的参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticlesQueryDTO {

    /**
     * 分页查询 - 第几页，从第一页开始，若不传默认为第一页
     */
    private Integer page = 1;

    /**
     * 分页查询 - 每页大小，若不传默认大小为5
     */
    private Integer pageSize = 5;

    /**
     * 排序字段，若不传或非法默认为点赞数排序
     */
    private String sortBy;
}

