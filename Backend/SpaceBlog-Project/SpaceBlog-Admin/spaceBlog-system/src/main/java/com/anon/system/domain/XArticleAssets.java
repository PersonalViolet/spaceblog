package com.anon.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 文章资产对象 x_article_assets
 *
 * @author byteknight
 * @date 2026-08-02
 */
public class XArticleAssets extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 资产ID */
    private Long id;

    /** 上传者用户ID（用户端） */
    private Long userId;

    /** 上传者用户ID（后台） */
    private Long adminUserId;

    /** 公网或 CDN 地址 */
    @Excel(name = "URL")
    private String url;

    /** 图片未显示时的备用文案 */
    private String altText;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setAdminUserId(Long adminUserId)
    {
        this.adminUserId = adminUserId;
    }

    public Long getAdminUserId()
    {
        return adminUserId;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    public String getUrl()
    {
        return url;
    }

    public void setAltText(String altText)
    {
        this.altText = altText;
    }

    public String getAltText()
    {
        return altText;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("adminUserId", getAdminUserId())
            .append("url", getUrl())
            .append("altText", getAltText())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
