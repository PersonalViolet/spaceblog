package com.anon.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 文章管理对象 x_article
 * 
 * @author byteknight
 * @date 2026-08-02
 */
public class XArticle extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文章ID */
    private String id;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 概要 */
    @Excel(name = "概要")
    private String summary;

    /** 封面图 ID */
    @Excel(name = "封面图 ID")
    private String coverAssetId;

    /** 封面图 URL */
    @Excel(name = "封面图 URL")
    private String coverAssetUrl;

    /** 点赞数 */
    @Excel(name = "点赞数")
    private String likes;

    /** 收藏数 */
    @Excel(name = "收藏数")
    private String stars;

    /** 浏览量 */
    @Excel(name = "浏览量")
    private String views;

    /** 是否显示 */
    @Excel(name = "是否显示")
    private Long isShow;

    /** 文章状态 */
    @Excel(name = "文章状态")
    private Long status;

    /** $column.columnComment */
    private String contentFormat;

    /** 备用：存放编辑器导出的 JSON（可选,暂时无用） */
    private String contentJson;

    /** 正文 Markdown 内容（瞬态，落库到 x_article_content 表） */
    private String contentMd;

    /** 乐观锁 */
    private Long version;

    /** 发表时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "发表时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date publishedAt;

    /** 后台创建人ID */
    @Excel(name = "后台创建人ID")
    private Long adminCreateBy;

    /** 用户创建人ID */
    @Excel(name = "用户创建人ID")
    private Long userCreateBy;

    /** 用户端作者名称，用于列表展示和筛选 */
    private String authorName;

    public String getAuthorName()
    {
        return authorName;
    }

    public void setAuthorName(String authorName)
    {
        this.authorName = authorName;
    }

    // 保留原有 userCreateBy 类型，另提供不丢失精度的 ID。
    public String getAuthorId()
    {
        return userCreateBy == null ? null : userCreateBy.toString();
    }

    /** 后台更新人ID */
    @Excel(name = "后台更新人ID")
    private Long adminUpdateBy;

    /** 用户更新人ID */
    @Excel(name = "用户更新人ID")
    private Long userUpdateBy;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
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

    public void setSummary(String summary) 
    {
        this.summary = summary;
    }

    public String getSummary() 
    {
        return summary;
    }

    public void setCoverAssetId(String coverAssetId) 
    {
        this.coverAssetId = coverAssetId;
    }

    public String getCoverAssetId() 
    {
        return coverAssetId;
    }

    public void setCoverAssetUrl(String coverAssetUrl) 
    {
        this.coverAssetUrl = coverAssetUrl;
    }

    public String getCoverAssetUrl() 
    {
        return coverAssetUrl;
    }

    public void setLikes(String likes) 
    {
        this.likes = likes;
    }

    public String getLikes() 
    {
        return likes;
    }

    public void setStars(String stars) 
    {
        this.stars = stars;
    }

    public String getStars() 
    {
        return stars;
    }

    public void setViews(String views) 
    {
        this.views = views;
    }

    public String getViews() 
    {
        return views;
    }

    public void setIsShow(Long isShow) 
    {
        this.isShow = isShow;
    }

    public Long getIsShow() 
    {
        return isShow;
    }

    public void setStatus(Long status) 
    {
        this.status = status;
    }

    public Long getStatus() 
    {
        return status;
    }

    public void setContentFormat(String contentFormat) 
    {
        this.contentFormat = contentFormat;
    }

    public String getContentFormat() 
    {
        return contentFormat;
    }

    public void setContentJson(String contentJson)
    {
        this.contentJson = contentJson;
    }

    public String getContentJson()
    {
        return contentJson;
    }

    public void setContentMd(String contentMd)
    {
        this.contentMd = contentMd;
    }

    public String getContentMd()
    {
        return contentMd;
    }

    public void setVersion(Long version)
    {
        this.version = version;
    }

    public Long getVersion() 
    {
        return version;
    }

    public void setPublishedAt(Date publishedAt) 
    {
        this.publishedAt = publishedAt;
    }

    public Date getPublishedAt() 
    {
        return publishedAt;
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
            .append("summary", getSummary())
            .append("coverAssetId", getCoverAssetId())
            .append("coverAssetUrl", getCoverAssetUrl())
            .append("likes", getLikes())
            .append("stars", getStars())
            .append("views", getViews())
            .append("isShow", getIsShow())
            .append("status", getStatus())
            .append("contentFormat", getContentFormat())
            .append("contentJson", getContentJson())
            .append("contentMd", getContentMd())
            .append("version", getVersion())
            .append("publishedAt", getPublishedAt())
            .append("remark", getRemark())
            .append("adminCreateBy", getAdminCreateBy())
            .append("userCreateBy", getUserCreateBy())
            .append("createTime", getCreateTime())
            .append("adminUpdateBy", getAdminUpdateBy())
            .append("userUpdateBy", getUserUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
