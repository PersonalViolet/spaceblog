package com.anon.system.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.anon.common.annotation.Log;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.common.enums.BusinessType;
import com.anon.system.domain.XArticle;
import com.anon.system.service.IXArticleService;
import com.anon.common.utils.poi.ExcelUtil;
import com.anon.common.core.page.TableDataInfo;

/**
 * 文章管理Controller
 * 
 * @author byteknight
 * @date 2026-08-02
 */
@RestController
@RequestMapping("/system/article")
public class XArticleController extends BaseController
{
    @Autowired
    private IXArticleService xArticleService;

    /**
     * 查询文章管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(XArticle xArticle)
    {
        startPage();
        List<XArticle> list = xArticleService.selectXArticleList(xArticle);
        return getDataTable(list);
    }

    /**
     * 导出文章管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:article:export')")
    @Log(title = "文章管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, XArticle xArticle)
    {
        List<XArticle> list = xArticleService.selectXArticleList(xArticle);
        ExcelUtil<XArticle> util = new ExcelUtil<XArticle>(XArticle.class);
        util.exportExcel(response, list, "文章管理数据");
    }

    /**
     * 获取文章管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:article:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(xArticleService.selectXArticleById(id));
    }

    /**
     * 获取文章正文内容（x_article_content.content_md）
     */
    @PreAuthorize("@ss.hasPermi('system:article:query')")
    @GetMapping(value = "/content/{articleId}")
    public AjaxResult getContent(@PathVariable("articleId") Long articleId)
    {
        return success(xArticleService.selectXArticleContentByArticleId(articleId));
    }

    /**
     * 新增文章管理
     */
    @PreAuthorize("@ss.hasPermi('system:article:add')")
    @Log(title = "文章管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody XArticle xArticle)
    {
        return toAjax(xArticleService.insertXArticle(xArticle));
    }

    /**
     * 修改文章管理
     */
    @PreAuthorize("@ss.hasPermi('system:article:edit')")
    @Log(title = "文章管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody XArticle xArticle)
    {
        return toAjax(xArticleService.updateXArticle(xArticle));
    }

    /**
     * 删除文章管理
     */
    @PreAuthorize("@ss.hasPermi('system:article:remove')")
    @Log(title = "文章管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(xArticleService.deleteXArticleByIds(ids));
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @GetMapping("/{articleId}/comments")
    public TableDataInfo comments(@PathVariable("articleId") Long articleId) {
        startPage();
        return getDataTable(xArticleService.listComments(articleId));
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @Log(title = "评论展示管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{articleId}/comments/{commentId}/visibility")
    public AjaxResult changeVisibility(@PathVariable("articleId") Long articleId,
                                       @PathVariable("commentId") Long commentId,
                                       @RequestParam("visible") boolean visible) {
        return xArticleService.changeCommentVisibility(articleId, commentId, visible)
                ? success() : error("评论不存在或状态已变化，请刷新");
    }
}
