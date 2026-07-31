package com.anon.system.service;

import java.util.List;
import com.anon.system.domain.XUser;

/**
 * 用户管理Service接口
 * 
 * @author byteknight
 * @date 2026-07-31
 */
public interface IXUserService 
{
    /**
     * 查询用户管理
     * 
     * @param id 用户管理主键
     * @return 用户管理
     */
    public XUser selectXUserById(Long id);

    /**
     * 查询用户管理列表
     * 
     * @param xUser 用户管理
     * @return 用户管理集合
     */
    public List<XUser> selectXUserList(XUser xUser);

    /**
     * 新增用户管理
     * 
     * @param xUser 用户管理
     * @return 结果
     */
    public int insertXUser(XUser xUser);

    /**
     * 修改用户管理
     * 
     * @param xUser 用户管理
     * @return 结果
     */
    public int updateXUser(XUser xUser);

    /**
     * 批量删除用户管理
     * 
     * @param ids 需要删除的用户管理主键集合
     * @return 结果
     */
    public int deleteXUserByIds(Long[] ids);

    /**
     * 删除用户管理信息
     * 
     * @param id 用户管理主键
     * @return 结果
     */
    public int deleteXUserById(Long id);
}
