package com.anon.spaceblogserver.modules.advertisement.service.impl;

import com.anon.spaceblogserver.modules.advertisement.POJO.Entity.Advertisement;
import com.anon.spaceblogserver.modules.advertisement.POJO.VO.AdvertisementVO;
import com.anon.spaceblogserver.modules.advertisement.mapper.AdvertisementMapper;
import com.anon.spaceblogserver.modules.advertisement.service.AdvertisementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 广告服务实现
 */
@Slf4j
@Service
public class AdvertisementServiceImpl implements AdvertisementService {

    @Autowired
    private AdvertisementMapper advertisementMapper;

    @Override
    public List<AdvertisementVO> listEnabled(String location) {
        List<Advertisement> advertisements = advertisementMapper.selectEnabled(location);
        if (advertisements == null || advertisements.isEmpty()) {
            return Collections.emptyList();
        }
        return advertisements.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * Entity 转 VO
     */
    private AdvertisementVO toVO(Advertisement ad) {
        AdvertisementVO vo = new AdvertisementVO();
        vo.setId(ad.getId());
        vo.setSortOrder(ad.getSortOrder());
        vo.setTitle(ad.getTitle());
        vo.setContent(ad.getContent());
        vo.setImageUrl(ad.getImageUrl());
        vo.setLocation(ad.getLocation());
        vo.setLinkUrl(ad.getLinkUrl());
        vo.setLinkText(ad.getLinkText());
        return vo;
    }
}
