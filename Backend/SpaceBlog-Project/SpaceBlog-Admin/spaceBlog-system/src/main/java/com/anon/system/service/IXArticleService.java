package com.anon.system.service;

import java.util.List;
import java.util.Map;
import com.anon.system.domain.XArticle;
import com.anon.system.domain.XArticleContent;

/**
 * 文章管理Service接口
 * 
 * @author byteknight
 * @date 2026-08-02
 */
public interface IXArticleService 
{
    /**
     * 查询文章管理
     * 
     * @param id 文章管理主键
     * @return 文章管理
     */
    public XArticle selectXArticleById(String id);

    /**
     * 查询文章管理列表
     * 
     * @param xArticle 文章管理
     * @return 文章管理集合
     */
    public List<XArticle> selectXArticleList(XArticle xArticle);

    /**
     * 新增文章管理
     * 
     * @param xArticle 文章管理
     * @return 结果
     */
    public int insertXArticle(XArticle xArticle);

    /**
     * 修改文章管理
     * 
     * @param xArticle 文章管理
     * @return 结果
     */
    public int updateXArticle(XArticle xArticle);

    /**
     * 按文章ID查询正文内容
     *
     * @param articleId 关联文章ID
     * @return 文章内容
     */
    public XArticleContent selectXArticleContentByArticleId(Long articleId);

    /**
     * 批量删除文章管理
     *
     * @param ids 需要删除的文章管理主键集合
     * @return 结果
     */
    public int deleteXArticleByIds(String[] ids);

    /**
     * 删除文章管理信息
     * 
     * @param id 文章管理主键
     * @return 结果
     */
    public int deleteXArticleById(String id);

    List<Map<String, Object>> listComments(Long articleId);

    boolean changeCommentVisibility(Long articleId, Long commentId, boolean visible);
}
