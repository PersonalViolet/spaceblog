package com.anon.spaceblogserver.modules.tag.controller.v1;

import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 标签相关接口
 */
@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.TAG + VersionConstant.V1)
public class TagController extends BaseController {

    @Autowired
    private TagService tagService;

    @GetMapping("/search")
    public AjaxResult searchTags(@RequestParam("keyword") String keyword) {
        return AjaxResult.success(tagService.searchTags(keyword));
    }

    /**
     * 按标签过滤内容（游标分页）
     * 当前实现 article，后续可扩展 user/video。
     */
    @GetMapping("/filter")
    public AjaxResult filterByTag(TagFilterQueryDTO queryDTO) {
	log.info("进入请求 /api/tag/v1/filter -> tag={}, targetType={}, sortBy={}, limit={}, lastCreateTime={}, lastLikes={}, lastId={}",
		queryDTO.getTag(),
		queryDTO.getTargetType(),
		queryDTO.getSortBy(),
		queryDTO.getLimit(),
		queryDTO.getLastCreateTime(),
		queryDTO.getLastLikes(),
		queryDTO.getLastId());

	TagCursorPageVO<?> result = tagService.filterByTag(queryDTO);

	log.info("返回结果 /api/tag/v1/filter -> size={}, nextCreateTime={}, nextLikes={}, nextId={}",
		result.getRecords() == null ? 0 : result.getRecords().size(),
		result.getCreateTime(),
		result.getLikes(),
		result.getId());

	return AjaxResult.success(result);
    }

}
