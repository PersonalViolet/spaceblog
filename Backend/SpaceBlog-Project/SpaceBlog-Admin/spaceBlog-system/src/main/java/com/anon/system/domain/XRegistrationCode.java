package com.anon.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 注册码管理对象（存储于 Redis，不落库）
 *
 * @author byteKnight
 * @date 2026-08-03
 */
public class XRegistrationCode extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 注册码 */
    @Excel(name = "注册码")
    private String code;

    /** 过期时间 */
    @Excel(name = "过期时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    /** 剩余有效秒数（列表时由 Redis TTL 计算，不落库） */
    private Long remainSeconds;

    public void setCode(String code)
    {
        this.code = code;
    }

    public String getCode()
    {
        return code;
    }

    public void setExpireTime(Date expireTime)
    {
        this.expireTime = expireTime;
    }

    public Date getExpireTime()
    {
        return expireTime;
    }

    public void setRemainSeconds(Long remainSeconds)
    {
        this.remainSeconds = remainSeconds;
    }

    public Long getRemainSeconds()
    {
        return remainSeconds;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("code", getCode())
            .append("expireTime", getExpireTime())
            .append("remainSeconds", getRemainSeconds())
            .append("createTime", getCreateTime())
            .toString();
    }
}
