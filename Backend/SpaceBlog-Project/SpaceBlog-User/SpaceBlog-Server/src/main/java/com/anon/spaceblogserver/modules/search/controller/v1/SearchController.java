package com.anon.spaceblogserver.modules.search.controller.v1;

import com.anon.common.constant.ApiPrefixConstant;
import com.anon.common.constant.VersionConstant;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.search.POJO.DTO.ArticleSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.DTO.UserSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.ArticleSearchResultVO;
import com.anon.spaceblogserver.modules.search.POJO.VO.UserSearchResultVO;
import com.anon.spaceblogserver.modules.search.service.ArticleSearchService;
import com.anon.spaceblogserver.modules.user.service.UserProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 搜索相关接口
 */
@Slf4j
@RestController
@RequestMapping(ApiPrefixConstant.SEARCH + VersionConstant.V1)
public class SearchController extends BaseController {

    @Autowired
    private ArticleSearchService articleSearchService;

    @Autowired
    private UserProfileService userProfileService;

    /**
     * 文章搜索：支持关键词高亮、多种排序、游标分页
     */
    @GetMapping("/article")
    public AjaxResult searchArticles(ArticleSearchQueryDTO queryDTO) {
        log.info("进入请求 /api/search/v1/article -> keyword={}, sortBy={}, limit={}, offset={}",
                queryDTO.getKeyword(), queryDTO.getSortBy(), queryDTO.getLimit(), queryDTO.getOffset());

        ArticleSearchResultVO result = articleSearchService.searchArticles(queryDTO);

        log.info("返回结果 /api/search/v1/article -> total={}, records={}, hasMore={}",
                result.getTotal(), result.getRecords() != null ? result.getRecords().size() : 0,
                result.getHasMore());
        return AjaxResult.success(result);
    }

    /**
     * 用户搜索：支持按 ID 精准查询或按用户名模糊查询
     */
    @GetMapping("/user")
    public AjaxResult searchUsers(UserSearchQueryDTO queryDTO) {
        log.info("进入请求 /api/search/v1/user -> keyword={}, searchType={}, limit={}, offset={}",
                queryDTO.getKeyword(), queryDTO.getSearchType(), queryDTO.getLimit(), queryDTO.getOffset());

        UserSearchResultVO result = userProfileService.searchUsers(queryDTO);

        log.info("返回结果 /api/search/v1/user -> total={}, records={}, hasMore={}",
                result.getTotal(), result.getRecords() != null ? result.getRecords().size() : 0,
                result.getHasMore());
        return AjaxResult.success(result);
    }
}
