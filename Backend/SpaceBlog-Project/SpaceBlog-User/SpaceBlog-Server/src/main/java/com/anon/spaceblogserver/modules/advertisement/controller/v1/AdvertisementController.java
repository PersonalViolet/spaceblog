package com.anon.spaceblogserver.modules.advertisement.controller.v1;

import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.advertisement.POJO.VO.AdvertisementVO;
import com.anon.spaceblogserver.modules.advertisement.service.AdvertisementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 广告相关接口
 */
@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.ADVERTISEMENT + VersionConstant.V1)
public class AdvertisementController extends BaseController {

    @Autowired
    private AdvertisementService advertisementService;

    /**
     * 获取广告列表
     * 只返回启用状态(status=1)的广告，可按广告位置(location)筛选
     *
     * @param location 广告位置（可选，不传则查询所有位置）
     * @return 广告列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(name = "location", required = false) String location) {
        log.info("进入请求 /api/advertisement/v1/list -> location={}", location);

        List<AdvertisementVO> list = advertisementService.listEnabled(location);

        log.info("返回结果 /api/advertisement/v1/list -> size={}", list.size());
        return AjaxResult.success(list);
    }
}
