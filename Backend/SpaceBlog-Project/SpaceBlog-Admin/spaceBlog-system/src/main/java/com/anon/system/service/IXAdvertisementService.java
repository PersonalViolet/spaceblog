package com.anon.system.service;

import java.util.List;
import com.anon.system.domain.XAdvertisement;

/**
 * 广告管理Service接口
 * 
 * @author byteKnight
 * @date 2026-08-03
 */
public interface IXAdvertisementService 
{
    /**
     * 查询广告管理
     * 
     * @param id 广告管理主键
     * @return 广告管理
     */
    public XAdvertisement selectXAdvertisementById(Long id);

    /**
     * 查询广告管理列表
     * 
     * @param xAdvertisement 广告管理
     * @return 广告管理集合
     */
    public List<XAdvertisement> selectXAdvertisementList(XAdvertisement xAdvertisement);

    /**
     * 新增广告管理
     * 
     * @param xAdvertisement 广告管理
     * @return 结果
     */
    public int insertXAdvertisement(XAdvertisement xAdvertisement);

    /**
     * 修改广告管理
     * 
     * @param xAdvertisement 广告管理
     * @return 结果
     */
    public int updateXAdvertisement(XAdvertisement xAdvertisement);

    /**
     * 批量删除广告管理
     * 
     * @param ids 需要删除的广告管理主键集合
     * @return 结果
     */
    public int deleteXAdvertisementByIds(Long[] ids);

    /**
     * 删除广告管理信息
     * 
     * @param id 广告管理主键
     * @return 结果
     */
    public int deleteXAdvertisementById(Long id);
}
