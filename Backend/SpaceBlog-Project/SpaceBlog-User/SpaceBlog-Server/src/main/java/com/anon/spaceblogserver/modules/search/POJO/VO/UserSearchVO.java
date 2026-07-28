package com.anon.spaceblogserver.modules.search.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户搜索结果条目 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchVO {

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像 URL
     */
    private String avatarUrl;
}
