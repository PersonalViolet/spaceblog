package com.anon.spaceblogserver.modules.auth.mapper;

import com.anon.common.POJO.Entity.Permission;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Set;

@Mapper
public interface AuthMapper {
    /**
     * 通过角色ID集合查询权限列表
     * (查询到的权限是启用状态)
     * @param roleIds 角色ID集合
     * @return 权限列表
     */
    @Deprecated
    List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds);


}
