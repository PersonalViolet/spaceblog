package com.anon.system.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;
import com.anon.common.core.redis.RedisCache;
import com.anon.common.exception.ServiceException;
import com.anon.common.utils.DateUtils;
import com.anon.common.utils.StringUtils;
import com.anon.system.domain.XRegistrationCode;
import com.anon.system.service.IXRegistrationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 注册码管理Service业务层处理（数据存储于 Redis，不落库）
 *
 * @author byteKnight
 * @date 2026-08-03
 */
@Service
public class XRegistrationCodeServiceImpl implements IXRegistrationCodeService
{
    /** 注册码 Redis key 前缀（与用户端保持一致） */
    private static final String REG_CODE_KEY = "register:code:";

    /** 自动生成注册码字符集（去除 0/O/1/I/L 易混淆字符） */
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private static final int CODE_LENGTH = 8;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private RedisCache redisCache;

    /**
     * 查询注册码管理列表（遍历 Redis keys）
     *
     * @return 注册码管理集合
     */
    @Override
    public List<XRegistrationCode> selectXRegistrationCodeList()
    {
        List<XRegistrationCode> list = new ArrayList<>();
        Collection<String> keys = redisCache.keys(REG_CODE_KEY + "*");
        if (keys != null)
        {
            for (String key : keys)
            {
                String code = key.substring(REG_CODE_KEY.length());
                Object obj = redisCache.getCacheObject(key);
                Long remain = redisCache.getExpire(key);
                // Redis 返回负数表示 key 已过期但尚未清除，跳过
                if (remain != null && remain < 0)
                {
                    continue;
                }
                XRegistrationCode reg = new XRegistrationCode();
                reg.setCode(code);
                if (obj instanceof XRegistrationCode)
                {
                    XRegistrationCode stored = (XRegistrationCode) obj;
                    reg.setCreateTime(stored.getCreateTime());
                }
                reg.setRemainSeconds(remain);
                list.add(reg);
            }
        }
        // 按创建时间倒序（创建时间为空排最后）
        list.sort(Comparator.comparing(XRegistrationCode::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    /**
     * 新增注册码（存 Redis，自带过期时间）
     *
     * @param xRegistrationCode 注册码管理
     * @return 结果
     */
    @Override
    public int insertXRegistrationCode(XRegistrationCode xRegistrationCode)
    {
        String code = xRegistrationCode.getCode();
        if (StringUtils.isEmpty(code))
        {
            code = generateCode();
        }
        else
        {
            code = code.trim().toUpperCase();
        }
        Date expireTime = xRegistrationCode.getExpireTime();
        if (expireTime == null)
        {
            throw new ServiceException("请设置过期时间");
        }
        long seconds = (expireTime.getTime() - System.currentTimeMillis()) / 1000;
        if (seconds <= 0)
        {
            throw new ServiceException("过期时间必须晚于当前时间");
        }
        String key = REG_CODE_KEY + code;
        if (Boolean.TRUE.equals(redisCache.hasKey(key)))
        {
            throw new ServiceException("注册码已存在");
        }
        // 存入对象仅承载创建时间等附属信息；有效性校验只依赖 key 是否存在
        XRegistrationCode store = new XRegistrationCode();
        store.setCode(code);
        store.setCreateTime(DateUtils.getNowDate());
        redisCache.setCacheObject(key, store, (int) seconds, TimeUnit.SECONDS);
        return 1;
    }

    /**
     * 修改注册码过期时间（重置 Redis TTL）
     *
     * @param xRegistrationCode 注册码管理
     * @return 结果
     */
    @Override
    public int updateXRegistrationCode(XRegistrationCode xRegistrationCode)
    {
        String code = xRegistrationCode.getCode();
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("注册码不能为空");
        }
        Date expireTime = xRegistrationCode.getExpireTime();
        if (expireTime == null)
        {
            throw new ServiceException("请设置过期时间");
        }
        long seconds = (expireTime.getTime() - System.currentTimeMillis()) / 1000;
        if (seconds <= 0)
        {
            throw new ServiceException("过期时间必须晚于当前时间");
        }
        String key = REG_CODE_KEY + code.trim().toUpperCase();
        if (!Boolean.TRUE.equals(redisCache.hasKey(key)))
        {
            throw new ServiceException("注册码不存在或已过期");
        }
        redisCache.expire(key, seconds, TimeUnit.SECONDS);
        return 1;
    }

    /**
     * 批量删除注册码
     *
     * @param codes 需要删除的注册码集合
     * @return 结果
     */
    @Override
    public int deleteXRegistrationCodes(String[] codes)
    {
        int count = 0;
        for (String code : codes)
        {
            if (redisCache.deleteObject(REG_CODE_KEY + code.trim().toUpperCase()))
            {
                count++;
            }
        }
        return count;
    }

    /**
     * 自动生成 8 位注册码（大写字母 + 数字，去除易混淆字符）
     *
     * @return 注册码
     */
    private String generateCode()
    {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++)
        {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
