package com.anon.system.service.impl;

import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import com.anon.common.utils.DateUtils;
import com.anon.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.anon.system.mapper.XArticleMapper;
import com.anon.system.mapper.XArticleAssetsMapper;
import com.anon.system.mapper.XArticleContentMapper;
import com.anon.system.domain.XArticle;
import com.anon.system.domain.XArticleAssets;
import com.anon.system.domain.XArticleContent;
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

    @Autowired
    private XArticleAssetsMapper xArticleAssetsMapper;

    @Autowired
    private XArticleContentMapper xArticleContentMapper;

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
    @Transactional
    public int insertXArticle(XArticle xArticle)
    {
        xArticle.setAdminCreateBy(SecurityUtils.getUserId());
        // 内容格式默认 markdown
        if (StringUtils.isBlank(xArticle.getContentFormat()))
        {
            xArticle.setContentFormat("markdown");
        }
        // 发布文章时记录发表时间
        if (xArticle.getStatus() != null && xArticle.getStatus() == 1L)
        {
            xArticle.setPublishedAt(DateUtils.getNowDate());
        }
        // 封面图同步 x_article_assets：存在则复用，否则新建
        if (StringUtils.isNotBlank(xArticle.getCoverAssetUrl()))
        {
            xArticle.setCoverAssetId(String.valueOf(upsertAsset(xArticle.getCoverAssetUrl())));
        }
        xArticle.setCreateTime(DateUtils.getNowDate());
        int rows = xArticleMapper.insertXArticle(xArticle);
        // 正文落库到 x_article_content
        if (StringUtils.isNotBlank(xArticle.getContentMd()) && StringUtils.isNotBlank(xArticle.getId()))
        {
            XArticleContent content = new XArticleContent();
            content.setArticleId(Long.valueOf(xArticle.getId()));
            content.setContentMd(xArticle.getContentMd());
            content.setCreateTime(DateUtils.getNowDate());
            xArticleContentMapper.insertXArticleContent(content);
        }
        return rows;
    }

    /**
     * 修改文章管理
     *
     * @param xArticle 文章管理
     * @return 结果
     */
    @Override
    @Transactional
    public int updateXArticle(XArticle xArticle)
    {
        XArticle origin = xArticleMapper.lockArticle(xArticle.getId());
        if (origin == null) {
            return 0;
        }
        if (xArticle.getIsShow() != null && xArticle.getIsShow() != 0L && xArticle.getIsShow() != 1L) {
            throw new com.anon.common.exception.ServiceException("文章展示状态只能为 0 或 1");
        }
        xArticle.setUserCreateBy(origin.getUserCreateBy());
        xArticle.setAdminUpdateBy(SecurityUtils.getUserId());
        // 文章状态由非发布改为发布时，更新发表时间；原本已是发布则保持不变
        if (xArticle.getStatus() != null && xArticle.getStatus() == 1L && StringUtils.isNotBlank(xArticle.getId()))
        {
            if (origin.getStatus() == null || origin.getStatus() != 1L)
            {
                xArticle.setPublishedAt(DateUtils.getNowDate());
            }
        }
        // 封面图同步 x_article_assets：存在则复用，否则新建
        if (StringUtils.isNotBlank(xArticle.getCoverAssetUrl()))
        {
            xArticle.setCoverAssetId(String.valueOf(upsertAsset(xArticle.getCoverAssetUrl())));
        }
        else
        {
            // 封面图被清空时避免空串落库
            xArticle.setCoverAssetUrl(null);
        }
        xArticle.setUpdateTime(DateUtils.getNowDate());
        int rows = xArticleMapper.updateXArticle(xArticle);
        if (rows > 0 && origin.getUserCreateBy() != null && xArticle.getIsShow() != null
                && !xArticle.getIsShow().equals(origin.getIsShow())) {
            xArticleMapper.notifyVisibility(xArticle.getId());
        }
        // 正文 upsert 到 x_article_content（article_id 一对一）
        if (StringUtils.isNotBlank(xArticle.getContentMd()) && StringUtils.isNotBlank(xArticle.getId()))
        {
            Long articleId = Long.valueOf(xArticle.getId());
            if (xArticleContentMapper.selectXArticleContentByArticleId(articleId) != null)
            {
                XArticleContent content = new XArticleContent();
                content.setArticleId(articleId);
                content.setContentMd(xArticle.getContentMd());
                content.setUpdateTime(DateUtils.getNowDate());
                xArticleContentMapper.updateXArticleContentByArticleId(content);
            }
            else
            {
                XArticleContent content = new XArticleContent();
                content.setArticleId(articleId);
                content.setContentMd(xArticle.getContentMd());
                content.setCreateTime(DateUtils.getNowDate());
                xArticleContentMapper.insertXArticleContent(content);
            }
        }
        return rows;
    }

    /**
     * 按文章ID查询正文内容
     *
     * @param articleId 关联文章ID
     * @return 文章内容
     */
    @Override
    public XArticleContent selectXArticleContentByArticleId(Long articleId)
    {
        return xArticleContentMapper.selectXArticleContentByArticleId(articleId);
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

    /**
     * 封面图同步 x_article_assets：按 URL 查，存在则复用 id，否则新建并返回 id
     *
     * @param url 图片 URL
     * @return 资产 id
     */
    private Long upsertAsset(String url)
    {
        XArticleAssets assets = xArticleAssetsMapper.selectXArticleAssetsByUrl(url);
        if (assets != null)
        {
            return assets.getId();
        }
        XArticleAssets newAssets = new XArticleAssets();
        // 后台操作记录 admin_user_id；user_id 同时填充以兼容非空约束
        newAssets.setAdminUserId(SecurityUtils.getUserId());
        newAssets.setUserId(SecurityUtils.getUserId());
        newAssets.setUrl(url);
        newAssets.setCreateTime(DateUtils.getNowDate());
        xArticleAssetsMapper.insertXArticleAssets(newAssets);
        return newAssets.getId();
    }

    @Override
    public List<Map<String, Object>> listComments(Long articleId) {
        return xArticleMapper.listComments(articleId);
    }

    @Override
    @Transactional
    public boolean changeCommentVisibility(Long articleId, Long commentId, boolean visible) {
        if (xArticleMapper.changeCommentVisibility(articleId, commentId, visible) != 1) {
            return false;
        }
        xArticleMapper.adjustParentReplyCount(commentId, visible ? 1 : -1);
        return true;
    }
}
