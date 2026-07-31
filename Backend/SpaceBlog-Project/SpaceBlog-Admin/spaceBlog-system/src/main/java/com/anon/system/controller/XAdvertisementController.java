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
import com.anon.system.domain.XAdvertisement;
import com.anon.system.service.IXAdvertisementService;
import com.anon.common.utils.poi.ExcelUtil;
import com.anon.common.core.page.TableDataInfo;

/**
 * 广告管理Controller
 * 
 * @author byteKnight
 * @date 2026-07-31
 */
@RestController
@RequestMapping("/system/advertisement")
public class XAdvertisementController extends BaseController
{
    @Autowired
    private IXAdvertisementService xAdvertisementService;

    /**
     * 查询广告管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:list')")
    @GetMapping("/list")
    public TableDataInfo list(XAdvertisement xAdvertisement)
    {
        startPage();
        List<XAdvertisement> list = xAdvertisementService.selectXAdvertisementList(xAdvertisement);
        return getDataTable(list);
    }

    /**
     * 导出广告管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:export')")
    @Log(title = "广告管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, XAdvertisement xAdvertisement)
    {
        List<XAdvertisement> list = xAdvertisementService.selectXAdvertisementList(xAdvertisement);
        ExcelUtil<XAdvertisement> util = new ExcelUtil<XAdvertisement>(XAdvertisement.class);
        util.exportExcel(response, list, "广告管理数据");
    }

    /**
     * 获取广告管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(xAdvertisementService.selectXAdvertisementById(id));
    }

    /**
     * 新增广告管理
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:add')")
    @Log(title = "广告管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody XAdvertisement xAdvertisement)
    {
        return toAjax(xAdvertisementService.insertXAdvertisement(xAdvertisement));
    }

    /**
     * 修改广告管理
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:edit')")
    @Log(title = "广告管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody XAdvertisement xAdvertisement)
    {
        return toAjax(xAdvertisementService.updateXAdvertisement(xAdvertisement));
    }

    /**
     * 删除广告管理
     */
    @PreAuthorize("@ss.hasPermi('system:advertisement:remove')")
    @Log(title = "广告管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(xAdvertisementService.deleteXAdvertisementByIds(ids));
    }
}
