package com.anon.spaceblogserver.modules.user.POJO.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    /**
     * ID
     */
    private Long id;


    /**
     * 用户ID
     */
    private Long userId;


    /**
     * 用户名
     */
    private String username;

    /**
     * 账号
     */
    private String account;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 个人简介
     */
    private String intro;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 文章数量
     */
    private Integer articleCount;

    /**
     * 收藏数量
     */
    private Integer starCount;

    /**
     * 点赞数量
     */
    private Integer likeCount;
}
