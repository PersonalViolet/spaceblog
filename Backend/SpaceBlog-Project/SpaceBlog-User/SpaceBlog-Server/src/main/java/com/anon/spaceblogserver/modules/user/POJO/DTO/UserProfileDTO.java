package com.anon.spaceblogserver.modules.user.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户资料DTO，用于接收修改用户资料的请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 个人简介
     */
    private String intro;
}