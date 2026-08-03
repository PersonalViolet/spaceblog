package com.anon.system.service.impl;

import java.util.List;
import com.anon.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.anon.system.mapper.XAdvertisementMapper;
import com.anon.system.domain.XAdvertisement;
import com.anon.system.service.IXAdvertisementService;

/**
 * 广告管理Service业务层处理
 * 
 * @author byteKnight
 * @date 2026-08-03
 */
@Service
public class XAdvertisementServiceImpl implements IXAdvertisementService 
{
    @Autowired
    private XAdvertisementMapper xAdvertisementMapper;

    /**
     * 查询广告管理
     * 
     * @param id 广告管理主键
     * @return 广告管理
     */
    @Override
    public XAdvertisement selectXAdvertisementById(Long id)
    {
        return xAdvertisementMapper.selectXAdvertisementById(id);
    }

    /**
     * 查询广告管理列表
     * 
     * @param xAdvertisement 广告管理
     * @return 广告管理
     */
    @Override
    public List<XAdvertisement> selectXAdvertisementList(XAdvertisement xAdvertisement)
    {
        return xAdvertisementMapper.selectXAdvertisementList(xAdvertisement);
    }

    /**
     * 新增广告管理
     * 
     * @param xAdvertisement 广告管理
     * @return 结果
     */
    @Override
    public int insertXAdvertisement(XAdvertisement xAdvertisement)
    {
        xAdvertisement.setCreateTime(DateUtils.getNowDate());
        return xAdvertisementMapper.insertXAdvertisement(xAdvertisement);
    }

    /**
     * 修改广告管理
     * 
     * @param xAdvertisement 广告管理
     * @return 结果
     */
    @Override
    public int updateXAdvertisement(XAdvertisement xAdvertisement)
    {
        xAdvertisement.setUpdateTime(DateUtils.getNowDate());
        return xAdvertisementMapper.updateXAdvertisement(xAdvertisement);
    }

    /**
     * 批量删除广告管理
     * 
     * @param ids 需要删除的广告管理主键
     * @return 结果
     */
    @Override
    public int deleteXAdvertisementByIds(Long[] ids)
    {
        return xAdvertisementMapper.deleteXAdvertisementByIds(ids);
    }

    /**
     * 删除广告管理信息
     * 
     * @param id 广告管理主键
     * @return 结果
     */
    @Override
    public int deleteXAdvertisementById(Long id)
    {
        return xAdvertisementMapper.deleteXAdvertisementById(id);
    }
}
