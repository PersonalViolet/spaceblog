package com.anon.spaceblogserver.modules.search.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文章搜索结果分页 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSearchResultVO {

    /**
     * 总命中数（Meilisearch 为预估值，非精确计数）
     */
    private Long total;

    /**
     * 当前页数据
     */
    private List<ArticleSearchVO> records;

    /**
     * 下一页偏移量（当前 offset + 当前返回条数），前端回传即可翻页
     */
    private Integer offset;

    /**
     * 是否还有更多结果
     */
    private Boolean hasMore;
}
