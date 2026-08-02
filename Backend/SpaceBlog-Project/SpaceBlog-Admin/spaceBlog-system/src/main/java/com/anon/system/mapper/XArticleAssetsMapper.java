package com.anon.system.mapper;

import com.anon.system.domain.XArticleAssets;

/**
 * 文章资产Mapper接口
 *
 * @author byteknight
 * @date 2026-08-02
 */
public interface XArticleAssetsMapper
{
    /**
     * 按 URL 查询资产（存在则复用）
     *
     * @param url 公网或 CDN 地址
     * @return 文章资产
     */
    public XArticleAssets selectXArticleAssetsByUrl(String url);

    /**
     * 新增文章资产
     *
     * @param xArticleAssets 文章资产
     * @return 结果
     */
    public int insertXArticleAssets(XArticleAssets xArticleAssets);
}
