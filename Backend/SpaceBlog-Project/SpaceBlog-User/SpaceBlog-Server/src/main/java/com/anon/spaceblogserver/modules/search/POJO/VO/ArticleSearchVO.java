package com.anon.spaceblogserver.modules.search.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 文章搜索结果单条 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSearchVO {

    private Long id;

    private String title;

    private String summary;

    private Long coverAssetId;

    private String coverAssetUrl;

    private Long likes;

    private Long stars;

    private Long views;

    private Long authorId;

    private String author;

    private Instant createTime;

    private Instant publishedAt;

    /**
     * 高亮标题（包含 <em> 标签），无匹配时为 null
     */
    private String highlightTitle;

    /**
     * 高亮摘要（包含 <em> 标签），无匹配时为 null
     */
    private String highlightSummary;
}
