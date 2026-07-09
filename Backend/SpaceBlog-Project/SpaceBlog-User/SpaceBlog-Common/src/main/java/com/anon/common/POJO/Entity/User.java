package com.anon.common.POJO.Entity;


import com.anon.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {
    /**
     * 账号（唯一登录凭证）
     */
    private String account;

    /**
     * 加密后的密码
     */
    private String password;

    /**
     * 状态：1启用，0禁用
     */
    private Integer status;


    /**
     * 邮箱
     */
    private String email;

    /**
     * 注册密钥
     */
    private String registerKey;

    /**
     * 版本号
     */
    private Integer version;
}
