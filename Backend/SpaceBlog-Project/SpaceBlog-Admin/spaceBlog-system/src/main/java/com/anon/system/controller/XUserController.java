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
import com.anon.system.domain.XUser;
import com.anon.system.service.IXUserService;
import com.anon.common.utils.poi.ExcelUtil;
import com.anon.common.core.page.TableDataInfo;

/**
 * 用户管理Controller
 * 
 * @author byteknight
 * @date 2026-07-31
 */
@RestController
@RequestMapping("/system/spaceblog_user")
public class XUserController extends BaseController
{
    @Autowired
    private IXUserService xUserService;

    /**
     * 查询用户管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:list')")
    @GetMapping("/list")
    public TableDataInfo list(XUser xUser)
    {
        startPage();
        List<XUser> list = xUserService.selectXUserList(xUser);
        return getDataTable(list);
    }

    /**
     * 导出用户管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:export')")
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, XUser xUser)
    {
        List<XUser> list = xUserService.selectXUserList(xUser);
        ExcelUtil<XUser> util = new ExcelUtil<XUser>(XUser.class);
        util.exportExcel(response, list, "用户管理数据");
    }

    /**
     * 获取用户管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(xUserService.selectXUserById(id));
    }

    /**
     * 新增用户管理（禁用）
     */
//    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:add')")
//    @Log(title = "用户管理", businessType = BusinessType.INSERT)
//    @PostMapping
//    public AjaxResult add(@RequestBody XUser xUser)
//    {
//        return toAjax(xUserService.insertXUser(xUser));
//    }

    /**
     * 修改用户管理
     */
    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody XUser xUser)
    {
        return toAjax(xUserService.updateXUser(xUser));
    }

    /**
     * 删除用户管理（禁用）
     */
//    @PreAuthorize("@ss.hasPermi('system:spaceblog_user:remove')")
//    @Log(title = "用户管理", businessType = BusinessType.DELETE)
//	@DeleteMapping("/{ids}")
//    public AjaxResult remove(@PathVariable Long[] ids)
//    {
//        return toAjax(xUserService.deleteXUserByIds(ids));
//    }
}
