package com.anon.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.anon.system.domain.XArticle;

/**
 * 文章管理Mapper接口
 * 
 * @author byteknight
 * @date 2026-08-02
 */
public interface XArticleMapper 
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
     * 删除文章管理
     * 
     * @param id 文章管理主键
     * @return 结果
     */
    public int deleteXArticleById(String id);

    /**
     * 批量删除文章管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteXArticleByIds(String[] ids);

    List<Map<String, Object>> listComments(@Param("articleId") Long articleId);

    int changeCommentVisibility(@Param("articleId") Long articleId, @Param("id") Long id,
                                @Param("visible") boolean visible);

    int adjustParentReplyCount(@Param("id") Long id, @Param("delta") int delta);

    XArticle lockArticle(@Param("id") String id);

    int notifyVisibility(@Param("id") String id);
}
