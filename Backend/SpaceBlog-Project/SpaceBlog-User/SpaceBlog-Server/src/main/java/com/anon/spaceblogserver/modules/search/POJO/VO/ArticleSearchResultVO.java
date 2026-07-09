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
     * 总命中数
     */
    private Long total;

    /**
     * 当前页数据
     */
    private List<ArticleSearchVO> records;

    /**
     * 下一页游标（取自最后一条记录的 sortValues，前端回传即可翻页）
     */
    private List<Object> searchAfter;
}
