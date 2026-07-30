package com.anon.spaceblogserver.modules.article.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文章游标分页 VO
 * 用于文章 Feed 流的游标分页返回，模式与 TagCursorPageVO 一致
 *
 * @param <T> 记录类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCursorPageVO<T> {

    /**
     * 下一页游标：发布时间（毫秒时间戳）
     * latest 模式下使用
     */
    private Long lastPublishedAt;

    /**
     * 下一页游标：推荐评分
     * recommended 模式下使用
     */
    private Long lastScore;

    /**
     * 下一页游标：文章 ID
     * 两种模式都使用，作为二级排序的游标
     */
    private Long lastId;

    /**
     * 当前页记录
     */
    private List<T> records;
}
