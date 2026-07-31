package com.anon.system.service.impl;

import java.util.List;
import com.anon.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.anon.system.mapper.XUserMapper;
import com.anon.system.domain.XUser;
import com.anon.system.service.IXUserService;

/**
 * 用户管理Service业务层处理
 * 
 * @author byteknight
 * @date 2026-07-31
 */
@Service
public class XUserServiceImpl implements IXUserService 
{
    @Autowired
    private XUserMapper xUserMapper;

    /**
     * 查询用户管理
     * 
     * @param id 用户管理主键
     * @return 用户管理
     */
    @Override
    public XUser selectXUserById(Long id)
    {
        return xUserMapper.selectXUserById(id);
    }

    /**
     * 查询用户管理列表
     * 
     * @param xUser 用户管理
     * @return 用户管理
     */
    @Override
    public List<XUser> selectXUserList(XUser xUser)
    {
        return xUserMapper.selectXUserList(xUser);
    }

    /**
     * 新增用户管理
     * 
     * @param xUser 用户管理
     * @return 结果
     */
    @Override
    public int insertXUser(XUser xUser)
    {
        xUser.setCreateTime(DateUtils.getNowDate());
        return xUserMapper.insertXUser(xUser);
    }

    /**
     * 修改用户管理
     * 
     * @param xUser 用户管理
     * @return 结果
     */
    @Override
    public int updateXUser(XUser xUser)
    {
        xUser.setUpdateTime(DateUtils.getNowDate());
        return xUserMapper.updateXUser(xUser);
    }

    /**
     * 批量删除用户管理
     * 
     * @param ids 需要删除的用户管理主键
     * @return 结果
     */
    @Override
    public int deleteXUserByIds(Long[] ids)
    {
        return xUserMapper.deleteXUserByIds(ids);
    }

    /**
     * 删除用户管理信息
     * 
     * @param id 用户管理主键
     * @return 结果
     */
    @Override
    public int deleteXUserById(Long id)
    {
        return xUserMapper.deleteXUserById(id);
    }
}
