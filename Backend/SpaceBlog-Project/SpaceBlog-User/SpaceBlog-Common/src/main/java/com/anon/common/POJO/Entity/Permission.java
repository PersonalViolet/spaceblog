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
public class Permission extends BaseEntity {
    /**
     * 权限编码（如blog:write, user:delete）
     */
    private String permCode;

    /**
     * 权限名称
     */
    private String permName;

    /**
     * 状态：1启用，0禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

