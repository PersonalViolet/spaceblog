package com.anon.common.POJO.DTO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegisterDTO {

    /**
     * 登录账号(纯数字,不少于六位数)
     */
    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^\\d{6,}$", message = "账号必须为纯数字且不少于6位")
    private String account;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    private String username;

    /**
     * 密码(原密码不少于8位数,前端使用SHA256加密)
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, message = "密码长度不能少于8位")
    private String password;

    /**
     * 头像Url
     */
    private String avatarUrl;

    /**
     * 注册密钥
     */
    private String registerKey;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;
}

