package com.anon.system.service.impl;

import java.util.List;
import com.anon.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.anon.system.mapper.XTagMapper;
import com.anon.system.domain.XTag;
import com.anon.system.service.IXTagService;

/**
 * 标签管理Service业务层处理
 * 
 * @author byteknight
 * @date 2026-07-31
 */
@Service
public class XTagServiceImpl implements IXTagService 
{
    @Autowired
    private XTagMapper xTagMapper;

    /**
     * 查询标签管理
     * 
     * @param id 标签管理主键
     * @return 标签管理
     */
    @Override
    public XTag selectXTagById(Long id)
    {
        return xTagMapper.selectXTagById(id);
    }

    /**
     * 查询标签管理列表
     * 
     * @param xTag 标签管理
     * @return 标签管理
     */
    @Override
    public List<XTag> selectXTagList(XTag xTag)
    {
        return xTagMapper.selectXTagList(xTag);
    }

    /**
     * 新增标签管理
     * 
     * @param xTag 标签管理
     * @return 结果
     */
    @Override
    public int insertXTag(XTag xTag)
    {
        xTag.setCreateTime(DateUtils.getNowDate());
        return xTagMapper.insertXTag(xTag);
    }

    /**
     * 修改标签管理
     * 
     * @param xTag 标签管理
     * @return 结果
     */
    @Override
    public int updateXTag(XTag xTag)
    {
        return xTagMapper.updateXTag(xTag);
    }

    /**
     * 批量删除标签管理
     * 
     * @param ids 需要删除的标签管理主键
     * @return 结果
     */
    @Override
    public int deleteXTagByIds(Long[] ids)
    {
        return xTagMapper.deleteXTagByIds(ids);
    }

    /**
     * 删除标签管理信息
     * 
     * @param id 标签管理主键
     * @return 结果
     */
    @Override
    public int deleteXTagById(Long id)
    {
        return xTagMapper.deleteXTagById(id);
    }
}
