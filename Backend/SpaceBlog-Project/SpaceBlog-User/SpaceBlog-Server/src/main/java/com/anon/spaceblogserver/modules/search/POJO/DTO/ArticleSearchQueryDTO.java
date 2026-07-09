package com.anon.spaceblogserver.modules.search.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
     * 游标分页：上一页最后一条记录的排序值（首次不传）
     */
    private List<String> searchAfter;
}
