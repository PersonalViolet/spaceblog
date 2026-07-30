package com.anon.spaceblogserver.modules.advertisement.mapper;

import com.anon.spaceblogserver.modules.advertisement.POJO.Entity.Advertisement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 广告 Mapper 接口
 */
@Mapper
public interface AdvertisementMapper {

    /**
     * 查询启用的广告列表，可按位置筛选
     *
     * @param location 广告位置（可选，为 null 时查询所有位置）
     * @return 启用的广告列表
     */
    List<Advertisement> selectEnabled(@Param("location") String location);
}
