package com.anon.spaceblogserver.modules.user.mapper;


import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface RoleMapper {

    /**
     * 通过角色ID集合查询权限列表
     * (查询到的权限是启用状态)
     * @param roleIds 角色ID集合
     * @return 权限列表
     */
    List<Permission> selectPermissionsByRoleIds(@Param("roleIds") Set<Long> roleIds);

    /**
     * 根据角色编码集合查询角色列表
     * (查询到的权限是启用状态)
     * @param roleCodes 角色编码集合
     * @return 角色集合
     */
    Set<Role> selectByRoleCodes(@Param("roleCodes") Set<String> roleCodes);

}
