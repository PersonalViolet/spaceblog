package com.anon.framework.security.entity;

import com.anon.common.POJO.Entity.User;
import com.anon.common.constant.UserStatusConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MyUserDetails implements Serializable,UserDetails {

    private static final long serialVersionUID = 1L;

    //用户
    private User user;

    //角色
    private Set<String> roleCodes;
    //权限
    private Set<String> permCodes;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> list =  new ArrayList<>();

        //如果角色不为空,则将角色加到list集合中
        if (!ObjectUtils.isEmpty(roleCodes)){
            roleCodes.forEach(roleCode -> list.add(new SimpleGrantedAuthority(roleCode)));
        }

        //如果权限不为空,则将权限加到list集合中
        if (!ObjectUtils.isEmpty(permCodes)){
            permCodes.forEach(permCode -> list.add(new SimpleGrantedAuthority(permCode)));
        }

        //返回集合
        return list;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * 获取账号,此处获得的是account,因为account是唯一的,我并不将username作为唯一
     * @return  获取账号
     */
    @Override
    public String getUsername() {
        return user.getAccount();
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.getUser().getStatus() != UserStatusConstants.USER_STATUS_DISABLE;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.getUser().getStatus() != UserStatusConstants.USER_STATUS_DISABLE;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.getUser().getStatus() != UserStatusConstants.USER_STATUS_DISABLE;
    }

    @Override
    public boolean isEnabled() {
        return this.getUser().getStatus() != UserStatusConstants.USER_STATUS_DISABLE;
    }
}
