package com.anon.spaceblogserver.modules.search.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章搜索请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSearchQueryDTO {

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 排序方式：relevance（相关度，默认）| createTime | views | likes
     */
    private String sortBy = "relevance";

    /**
     * 每页大小，默认 10
     */
    private Integer limit = 10;

    /**
     * 偏移量分页：跳过的记录数（首次传 0 或不传）
     */
    private Integer offset = 0;
}
