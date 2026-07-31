package com.anon.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 标签管理对象 x_tag
 * 
 * @author byteknight
 * @date 2026-07-31
 */
public class XTag extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 标签名 */
    @Excel(name = "标签名")
    private String slug;

    /** 引用数量 */
    @Excel(name = "引用数量")
    private Long count;

    /** 标签状态 */
    @Excel(name = "标签状态")
    private Long status;

    /** 创建人ID -- 后台 */
    private Long adminCreateBy;

    /** 创建人ID -- 用户端 */
    private Long userCreateBy;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setSlug(String slug) 
    {
        this.slug = slug;
    }

    public String getSlug() 
    {
        return slug;
    }

    public void setCount(Long count) 
    {
        this.count = count;
    }

    public Long getCount() 
    {
        return count;
    }

    public void setStatus(Long status) 
    {
        this.status = status;
    }

    public Long getStatus() 
    {
        return status;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("slug", getSlug())
            .append("count", getCount())
            .append("status", getStatus())
            .append("adminCreateBy", getAdminCreateBy())
            .append("userCreateBy", getUserCreateBy())
            .append("createTime", getCreateTime())
            .toString();
    }
}
