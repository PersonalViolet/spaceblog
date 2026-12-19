package com.anon.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 广告管理对象 x_advertisement
 * 
 * @author byteKnight
 * @date 2026-08-03
 */
public class XAdvertisement extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 广告ID */
    private Long id;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 内容 */
    @Excel(name = "内容")
    private String content;

    /** 图片链接 */
    @Excel(name = "图片链接")
    private String imageUrl;

    /** 广告位置 */
    @Excel(name = "广告位置")
    private String location;

    @Excel(name = "显示顺序")
    private Integer sortOrder;

    /** 广告状态 */
    @Excel(name = "广告状态")
    private Long status;

    /** 广告链接 */
    @Excel(name = "广告链接")
    private String linkUrl;

    /** 按钮文字 */
    @Excel(name = "按钮文字")
    private String linkText;

    /** 后台创建人ID */
    private Long adminCreateBy;

    /** 用户端创建人 */
    private Long userCreateBy;

    /** 后台更新人ID --  */
    private Long adminUpdateBy;

    /** 用户端更新人ID */
    private Long userUpdateBy;

    public Integer getSortOrder()
    {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder)
    {
        this.sortOrder = sortOrder;
    }

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setImageUrl(String imageUrl) 
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() 
    {
        return imageUrl;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setStatus(Long status) 
    {
        this.status = status;
    }

    public Long getStatus() 
    {
        return status;
    }

    public void setLinkUrl(String linkUrl) 
    {
        this.linkUrl = linkUrl;
    }

    public String getLinkUrl() 
    {
        return linkUrl;
    }

    public void setLinkText(String linkText) 
    {
        this.linkText = linkText;
    }

    public String getLinkText() 
    {
        return linkText;
    }

    public void setAdminCreateBy(Long adminCreateBy) 
    {
        this.adminCreateBy = adminCreateBy;
    }

    public Long getAdminCreateBy() 
    {
        return adminCreateBy;
    }

    public void setUserCreateBy(Long userCreateBy) 
    {
        this.userCreateBy = userCreateBy;
    }

    public Long getUserCreateBy() 
    {
        return userCreateBy;
    }

    public void setAdminUpdateBy(Long adminUpdateBy) 
    {
        this.adminUpdateBy = adminUpdateBy;
    }

    public Long getAdminUpdateBy() 
    {
        return adminUpdateBy;
    }

    public void setUserUpdateBy(Long userUpdateBy) 
    {
        this.userUpdateBy = userUpdateBy;
    }

    public Long getUserUpdateBy() 
    {
        return userUpdateBy;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("title", getTitle())
            .append("content", getContent())
            .append("imageUrl", getImageUrl())
            .append("location", getLocation())
            .append("status", getStatus())
            .append("linkUrl", getLinkUrl())
            .append("linkText", getLinkText())
            .append("adminCreateBy", getAdminCreateBy())
            .append("userCreateBy", getUserCreateBy())
            .append("createTime", getCreateTime())
            .append("adminUpdateBy", getAdminUpdateBy())
            .append("userUpdateBy", getUserUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
