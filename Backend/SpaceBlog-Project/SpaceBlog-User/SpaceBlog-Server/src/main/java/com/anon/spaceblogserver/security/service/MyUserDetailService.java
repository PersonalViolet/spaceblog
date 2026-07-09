package com.anon.spaceblogserver.security.service;


import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.framework.security.service.IUserDetailsService;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Slf4j
@Service
public class MyUserDetailService implements IUserDetailsService {


    @Autowired
    private UserReadApi userReadApi;

    /**
     * 修改了SpringSecurity的参数名称,从username改为account,为实现用户名能重复
     * @param account
     * @return 返回自定义的MyUserDetails
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String account) throws UsernameNotFoundException {
        //查询账号是否存在
        User user = userReadApi.getUserByAccount(account);
        if (user == null){
            throw new UsernameNotFoundException("账号不存在");
        }

        Long userId = user.getId();
        MyUserDetails myUserDetails = new MyUserDetails();
        myUserDetails.setUser(user);
        //查询用户的角色
        List<Role> roles = userReadApi.selectRolesByUserId(userId);
        if (roles == null || roles.isEmpty()){
            //没有角色,说明没有任何权限,直接返回
            return myUserDetails;
        }
        // 提取角色编码/提取角色ID
        Set<String> roleCodes = new HashSet<>();
        Set<Long> rolesIds = new HashSet<>();
        for (Role role : roles) {
            roleCodes.add(role.getRoleCode());
            rolesIds.add(role.getId());
        }
        log.info("角色编码集合:{}",roleCodes);
        log.info("角色ID集合:{}",rolesIds);
        // 将角色编码集合设置到 MyUserDetails 中
        myUserDetails.setRoleCodes(roleCodes);

        //查询角色的权限
        List<Permission> permissions = userReadApi.selectPermissionsByRoleIds(rolesIds);
        log.info("权限编码集合:{}",permissions);
        if (permissions == null || permissions.isEmpty()){
            return myUserDetails;
        }
        // 提取权限编码
        Set<String> permCodes = new HashSet<>();
        for (Permission permission : permissions) {
            permCodes.add(permission.getPermCode());
        }
        myUserDetails.setPermCodes(permCodes);
        log.info("myUserDetails -> {}",myUserDetails);
        //返回MyUserDetails
        return myUserDetails;
    }
}
