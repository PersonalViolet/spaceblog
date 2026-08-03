package com.anon.system.service;

import java.util.List;
import com.anon.system.domain.XRegistrationCode;

/**
 * 注册码管理Service接口
 *
 * @author byteKnight
 * @date 2026-08-03
 */
public interface IXRegistrationCodeService
{
    /**
     * 查询注册码管理列表（遍历 Redis keys）
     *
     * @return 注册码管理集合
     */
    public List<XRegistrationCode> selectXRegistrationCodeList();

    /**
     * 新增注册码（存 Redis，带过期时间）
     *
     * @param xRegistrationCode 注册码管理
     * @return 结果
     */
    public int insertXRegistrationCode(XRegistrationCode xRegistrationCode);

    /**
     * 修改注册码过期时间（重新设置 Redis TTL）
     *
     * @param xRegistrationCode 注册码管理
     * @return 结果
     */
    public int updateXRegistrationCode(XRegistrationCode xRegistrationCode);

    /**
     * 批量删除注册码
     *
     * @param codes 需要删除的注册码集合
     * @return 结果
     */
    public int deleteXRegistrationCodes(String[] codes);
}
