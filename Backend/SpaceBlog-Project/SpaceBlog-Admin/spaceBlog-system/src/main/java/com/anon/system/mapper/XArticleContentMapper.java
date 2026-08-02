package com.anon.system.mapper;

import com.anon.system.domain.XArticleContent;

/**
 * 文章 Markdown 内容Mapper接口
 *
 * @author byteknight
 * @date 2026-08-02
 */
public interface XArticleContentMapper
{
    /**
     * 按文章ID查询内容
     *
     * @param articleId 关联文章ID
     * @return 文章内容
     */
    public XArticleContent selectXArticleContentByArticleId(Long articleId);

    /**
     * 新增文章内容
     *
     * @param xArticleContent 文章内容
     * @return 结果
     */
    public int insertXArticleContent(XArticleContent xArticleContent);

    /**
     * 按文章ID修改内容
     *
     * @param xArticleContent 文章内容
     * @return 结果
     */
    public int updateXArticleContentByArticleId(XArticleContent xArticleContent);
}
