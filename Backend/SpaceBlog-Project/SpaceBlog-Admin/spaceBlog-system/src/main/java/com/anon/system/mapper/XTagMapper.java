package com.anon.system.mapper;

import java.util.List;
import com.anon.system.domain.XTag;

/**
 * 标签管理Mapper接口
 * 
 * @author byteknight
 * @date 2026-07-31
 */
public interface XTagMapper 
{
    /**
     * 查询标签管理
     * 
     * @param id 标签管理主键
     * @return 标签管理
     */
    public XTag selectXTagById(Long id);

    /**
     * 查询标签管理列表
     * 
     * @param xTag 标签管理
     * @return 标签管理集合
     */
    public List<XTag> selectXTagList(XTag xTag);

    /**
     * 新增标签管理
     * 
     * @param xTag 标签管理
     * @return 结果
     */
    public int insertXTag(XTag xTag);

    /**
     * 修改标签管理
     * 
     * @param xTag 标签管理
     * @return 结果
     */
    public int updateXTag(XTag xTag);

    /**
     * 删除标签管理
     * 
     * @param id 标签管理主键
     * @return 结果
     */
    public int deleteXTagById(Long id);

    /**
     * 批量删除标签管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteXTagByIds(Long[] ids);
}
