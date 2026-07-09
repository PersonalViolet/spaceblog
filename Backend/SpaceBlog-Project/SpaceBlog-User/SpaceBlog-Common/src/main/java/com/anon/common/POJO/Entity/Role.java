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
public class Role extends BaseEntity {
    /**
     * 角色编码（如ROLE_ADMIN, ROLE_USER）
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 状态：1启用，0禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

