package com.anon.spaceblogserver.modules.auth.mapper;

import com.anon.common.POJO.Entity.Permission;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Set;

@Mapper
public interface AuthMapper {

    @Select("SELECT password FROM x_user WHERE id = #{userId} AND status = 1")
    String passwordForChange(Long userId);

    @Select("SELECT password FROM x_user WHERE id = #{userId} AND status = 1 LOCK IN SHARE MODE")
    String currentPassword(Long userId);

    @Update("UPDATE x_user SET password = #{encoded}, user_update_by = #{userId}, version = version + 1 " +
            "WHERE id = #{userId} AND status = 1 AND BINARY password = #{previous}")
    int replacePassword(@Param("userId") Long userId, @Param("previous") String previous,
                        @Param("encoded") String encoded);


    /**
     * 通过角色ID集合查询权限列表
     * (查询到的权限是启用状态)
     * @param roleIds 角色ID集合
     * @return 权限列表
     */
    @Deprecated
    List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds);


}
