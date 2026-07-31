package com.anon.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.anon.common.annotation.Excel;
import com.anon.common.core.domain.BaseEntity;

/**
 * 用户管理对象 x_user
 * 
 * @author byteknight
 * @date 2026-07-31
 */
public class XUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 账号 */
    @Excel(name = "账号")
    private String account;

    /** 加密密码 */
    @Excel(name = "加密密码")
    private String password;

    /** 状态 */
    @Excel(name = "状态")
    private Long status;

    /** 邮箱地址 */
    @Excel(name = "邮箱地址")
    private String email;

    /** 注册密钥 */
    @Excel(name = "注册密钥")
    private String registerKey;

    /** 版本号，用于乐观锁控制 */
    private Long version;

    /**  */
    private Long adminCreateBy;

    /**  */
    private Long userCreateBy;

    /**  */
    private Long adminUpdateBy;

    /**  */
    private Long userUpdateBy;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setAccount(String account) 
    {
        this.account = account;
    }

    public String getAccount() 
    {
        return account;
    }

    public void setPassword(String password) 
    {
        this.password = password;
    }

    public String getPassword() 
    {
        return password;
    }

    public void setStatus(Long status) 
    {
        this.status = status;
    }

    public Long getStatus() 
    {
        return status;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setRegisterKey(String registerKey) 
    {
        this.registerKey = registerKey;
    }

    public String getRegisterKey() 
    {
        return registerKey;
    }

    public void setVersion(Long version) 
    {
        this.version = version;
    }

    public Long getVersion() 
    {
        return version;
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
            .append("account", getAccount())
            .append("password", getPassword())
            .append("status", getStatus())
            .append("email", getEmail())
            .append("registerKey", getRegisterKey())
            .append("version", getVersion())
            .append("adminCreateBy", getAdminCreateBy())
            .append("userCreateBy", getUserCreateBy())
            .append("createTime", getCreateTime())
            .append("adminUpdateBy", getAdminUpdateBy())
            .append("userUpdateBy", getUserUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
