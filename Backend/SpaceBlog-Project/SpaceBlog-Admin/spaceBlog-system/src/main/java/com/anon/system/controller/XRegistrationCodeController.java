package com.anon.system.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.anon.common.annotation.Log;
import com.anon.common.core.controller.BaseController;
import com.anon.common.core.domain.AjaxResult;
import com.anon.common.core.page.TableDataInfo;
import com.anon.common.enums.BusinessType;
import com.anon.system.domain.XRegistrationCode;
import com.anon.system.service.IXRegistrationCodeService;

/**
 * 注册码管理Controller（数据存储于 Redis）
 *
 * @author byteKnight
 * @date 2026-08-03
 */
@RestController
@RequestMapping("/system/registration_code")
public class XRegistrationCodeController extends BaseController
{
    @Autowired
    private IXRegistrationCodeService xRegistrationCodeService;

    /**
     * 查询注册码管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:registration_code:list')")
    @GetMapping("/list")
    public TableDataInfo list()
    {
        List<XRegistrationCode> list = xRegistrationCodeService.selectXRegistrationCodeList();
        return getDataTable(list);
    }

    /**
     * 新增注册码
     */
    @PreAuthorize("@ss.hasPermi('system:registration_code:add')")
    @Log(title = "注册码管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody XRegistrationCode xRegistrationCode)
    {
        return toAjax(xRegistrationCodeService.insertXRegistrationCode(xRegistrationCode));
    }

    /**
     * 修改注册码过期时间
     */
    @PreAuthorize("@ss.hasPermi('system:registration_code:edit')")
    @Log(title = "注册码管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody XRegistrationCode xRegistrationCode)
    {
        return toAjax(xRegistrationCodeService.updateXRegistrationCode(xRegistrationCode));
    }

    /**
     * 删除注册码
     */
    @PreAuthorize("@ss.hasPermi('system:registration_code:remove')")
    @Log(title = "注册码管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{codes}")
    public AjaxResult remove(@PathVariable String[] codes)
    {
        return toAjax(xRegistrationCodeService.deleteXRegistrationCodes(codes));
    }
}
