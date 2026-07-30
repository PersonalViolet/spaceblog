package com.anon.spaceblogserver.modules.advertisement.service;

import com.anon.spaceblogserver.modules.advertisement.POJO.VO.AdvertisementVO;

import java.util.List;

/**
 * 广告服务接口
 */
public interface AdvertisementService {

    /**
     * 获取启用的广告列表，可按位置筛选
     *
     * @param location 广告位置（可选，为 null 时查询所有位置）
     * @return 广告 VO 列表
     */
    List<AdvertisementVO> listEnabled(String location);
}
