package com.anon.spaceblogserver.modules.search.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户搜索请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchQueryDTO {

    /**
     * 搜索关键词（用户 ID 或用户名）
     */
    private String keyword;

    /**
     * 搜索类型：id（精准匹配用户ID）| username（模糊匹配用户名），默认 username
     */
    private String searchType = "username";

    /**
     * 每页大小，默认 10
     */
    private Integer limit = 10;

    /**
     * 偏移量分页：跳过的记录数（首次传 0 或不传）
     */
    private Integer offset = 0;
}
