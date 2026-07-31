package com.anon.system.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.anon.system.domain.XTag;
import com.anon.system.service.IXTagService;
import com.anon.common.utils.poi.ExcelUtil;
import com.anon.common.core.page.TableDataInfo;

/**
 * 标签管理Controller
 * 
 * @author byteknight
 * @date 2026-07-31
 */
@RestController
@RequestMapping("/system/tag")
public class XTagController extends BaseController
{
    @Autowired
    private IXTagService xTagService;

    /**
     * 查询标签管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:tag:list')")
    @GetMapping("/list")
    public TableDataInfo list(XTag xTag)
    {
        startPage();
        List<XTag> list = xTagService.selectXTagList(xTag);
        return getDataTable(list);
    }

    /**
     * 导出标签管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:tag:export')")
    @Log(title = "标签管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, XTag xTag)
    {
        List<XTag> list = xTagService.selectXTagList(xTag);
        ExcelUtil<XTag> util = new ExcelUtil<XTag>(XTag.class);
        util.exportExcel(response, list, "标签管理数据");
    }

    /**
     * 获取标签管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:tag:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(xTagService.selectXTagById(id));
    }

    /**
     * 新增标签管理
     */
    @PreAuthorize("@ss.hasPermi('system:tag:add')")
    @Log(title = "标签管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody XTag xTag)
    {
        return toAjax(xTagService.insertXTag(xTag));
    }

    /**
     * 修改标签管理
     */
    @PreAuthorize("@ss.hasPermi('system:tag:edit')")
    @Log(title = "标签管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody XTag xTag)
    {
        return toAjax(xTagService.updateXTag(xTag));
    }

    /**
     * 删除标签管理（禁用）
     */
//    @PreAuthorize("@ss.hasPermi('system:tag:remove')")
//    @Log(title = "标签管理", businessType = BusinessType.DELETE)
//	@DeleteMapping("/{ids}")
//    public AjaxResult remove(@PathVariable Long[] ids)
//    {
//        return toAjax(xTagService.deleteXTagByIds(ids));
//    }
}
