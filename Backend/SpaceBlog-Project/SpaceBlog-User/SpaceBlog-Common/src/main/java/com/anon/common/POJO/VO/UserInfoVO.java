package com.anon.common.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户信息视图对象（VO），用于前端展示用户相关信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO {
    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 角色列表（如：ROLE_A、ROLE_B）
     */
    private List<String> rolesCode;

    /**
     * 权限列表（如：a、b、c）
     */
    private List<String> permsCode;

    /**
     * 是否记住我
     */
    private Boolean rememberMe;

}
