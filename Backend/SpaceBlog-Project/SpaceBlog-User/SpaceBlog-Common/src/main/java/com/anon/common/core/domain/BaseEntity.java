package com.anon.common.core.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Entity基类
 * 
 * @author ruoyi
 */
@Data
public class BaseEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 搜索值 */
    @JsonIgnore
    private String searchValue;

    /** id  */
    private Long id;

    /** 创建者 --后台 */
    private String adminCreateBy;
    /** 创建者 -- 用户端 */
    private String userCreateBy;

    /** 创建时间 */
    private Instant createTime;

    /** 更新者 -- 后台 */
    private String adminUpdateBy;
    /** 创建者 -- 用户端 */
    private String userUpdateBy;

    /** 更新时间 */
    private Instant updateTime;

    /** 备注 */
    private String remark;

    /** 请求参数 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params;

    public Map<String, Object> getParams()
    {
        if (params == null)
        {
            params = new HashMap<>();
        }
        return params;
    }

}
