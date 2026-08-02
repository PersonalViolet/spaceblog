package com.anon.system.service.impl;

import java.util.List;
import com.anon.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.anon.system.mapper.XArticleMapper;
import com.anon.system.domain.XArticle;
import com.anon.system.service.IXArticleService;

/**
 * 文章管理Service业务层处理
 * 
 * @author byteknight
 * @date 2026-08-02
 */
@Service
public class XArticleServiceImpl implements IXArticleService 
{
    @Autowired
    private XArticleMapper xArticleMapper;

    /**
     * 查询文章管理
     * 
     * @param id 文章管理主键
     * @return 文章管理
     */
    @Override
    public XArticle selectXArticleById(String id)
    {
        return xArticleMapper.selectXArticleById(id);
    }

    /**
     * 查询文章管理列表
     * 
     * @param xArticle 文章管理
     * @return 文章管理
     */
    @Override
    public List<XArticle> selectXArticleList(XArticle xArticle)
    {
        return xArticleMapper.selectXArticleList(xArticle);
    }

    /**
     * 新增文章管理
     * 
     * @param xArticle 文章管理
     * @return 结果
     */
    @Override
    public int insertXArticle(XArticle xArticle)
    {
        xArticle.setCreateTime(DateUtils.getNowDate());
        return xArticleMapper.insertXArticle(xArticle);
    }

    /**
     * 修改文章管理
     * 
     * @param xArticle 文章管理
     * @return 结果
     */
    @Override
    public int updateXArticle(XArticle xArticle)
    {
        xArticle.setUpdateTime(DateUtils.getNowDate());
        return xArticleMapper.updateXArticle(xArticle);
    }

    /**
     * 批量删除文章管理
     * 
     * @param ids 需要删除的文章管理主键
     * @return 结果
     */
    @Override
    public int deleteXArticleByIds(String[] ids)
    {
        return xArticleMapper.deleteXArticleByIds(ids);
    }

    /**
     * 删除文章管理信息
     * 
     * @param id 文章管理主键
     * @return 结果
     */
    @Override
    public int deleteXArticleById(String id)
    {
        return xArticleMapper.deleteXArticleById(id);
    }
}
