package com.anon.spaceblogserver.modules.user.mapper;


import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

@Mapper
public interface UserMapper {

    /**
     * 根据账号查询用户
     * @param account 唯一账户
     * @return 返回用户
     */
    @Select("select id, account, password, status, admin_create_by, user_create_by, create_time, admin_update_by, user_update_by, update_time, remark" +
            " from x_user where account = #{account}")
    public User selectUserByAccount(String account);

    /**
     * 通过用户ID查询角色列表
     * (查询到的角色是启用状态)
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<Role> selectRolesByUserId(Long userId);

    public int insertUserRole(@Param("userId") Long userId, @Param("roleIds") Set<Long> roleIds);


    /**
     * 插入单个用户
     * @param user 用户实体
     * @return 插入行数
     */
    public int insertUser(User user);

    public int updateUser(User user);

    public int updateUserWithVersion(User user);


    @Select("SELECT id, account, password, status, admin_create_by, user_create_by, create_time, admin_update_by, user_update_by, update_time, remark from x_user where id = #{userId}")
    User selectUserById(Long userId);
}
