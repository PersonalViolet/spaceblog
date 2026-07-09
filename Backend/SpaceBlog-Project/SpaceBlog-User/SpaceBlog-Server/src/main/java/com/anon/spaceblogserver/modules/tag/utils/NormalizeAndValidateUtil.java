package com.anon.spaceblogserver.modules.tag.utils;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.constants.TagSortByConstant;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.anon.spaceblogserver.modules.tag.constants.TagValidationConstant.DEFAULT_LIMIT;
import static com.anon.spaceblogserver.modules.tag.constants.TagValidationConstant.MAX_LIMIT;

public class NormalizeAndValidateUtil {

    /**
     * 标准化目标类型
     * 处理规则：
     * 1. 去除首尾空白字符
     * 2. 转换为小写（使用 Locale.ROOT 保证一致性）
     * 3. 如果结果为空字符串，返回 null
     *
     * @param targetType 输入的目标类型
     * @return String 标准化后的目标类型，非法输入返回 null
     */
    public static String normalizeTargetType(String targetType) {
        if (StringUtils.isBlank(targetType)) {
            return null;
        }
        return targetType.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 标准化标签显示名称
     * 处理规则：
     * 1. 去除首尾空白字符
     * 2. 将连续空白字符替换为单个空格
     * 3. 如果结果为空字符串，返回 null
     *
     * @param inputTagName 输入的标签名称
     * @return String 标准化后的显示名称，非法输入返回 null
     */
    public static String normalizeDisplayName(String inputTagName) {
        if (StringUtils.isBlank(inputTagName)) {
            return null;
        }
        String displayName = inputTagName.trim().replaceAll("\\s+", " ");
        return displayName.isEmpty() ? null : displayName;
    }

    /**
     * 将显示名称转换为 slug 格式
     * 转换规则：
     * 1. 转换为小写（使用 Locale.ROOT 保证一致性）
     * 2. 空格替换为连字符（-）
     * 3. 多个连续连字符(例如---)压缩为单个
     * 4. 移除开头和结尾的连字符
     * 5. 如果结果为空，返回 null
     *
     * @param displayName 标签的显示名称
     * @return String slug 格式的标签标识，非法输入返回 null
     */
    public static String normalizeSlug(String displayName) {
        if (StringUtils.isBlank(displayName)) {
            return null;
        }
        String slug = displayName.trim().toLowerCase(Locale.ROOT)   // 转换为小写
                .replaceAll("\\s+", "-")    // 空格替换为连字符
                .replaceAll("-{2,}", "-")   // 多个连续连字符压缩为单个
                .replaceAll("^-+", "")      // 移除开头的连字符
                .replaceAll("-+$", "");     // 移除结尾的连字符
        return slug;
    }



    /**
     * 标准化分页限制大小（limit）
     * 处理规则：
     * 1. 如果输入为 null 或小于等于 0，使用默认值 DEFAULT_LIMIT
     * 2. 如果输入超过最大值 MAX_LIMIT，限制为 MAX_LIMIT
     * 3. 否则使用输入值
     *
     * @param inputLimit 输入的分页大小
     * @return int 标准化后的分页大小
     */
    public static int normalizeLimit(Integer inputLimit) {
        if (inputLimit == null || inputLimit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(inputLimit, MAX_LIMIT);
    }



    /**
     * 标准化排序字段
     * 处理规则：
     * 1. 如果输入为 null 或空字符串，使用默认值 createTime
     * 2. 只支持两种排序方式：createTime 和 likes
     * 3. 如果不支持该排序方式，抛出客户端异常
     *
     * @param inputSortBy 输入的排序字段名
     * @return String 标准化后的排序字段名
     * @throws ClientException 当排序方式不支持时抛出
     */
    public static String normalizeSortBy(String inputSortBy) {
        String sortBy = StringUtils.defaultIfBlank(inputSortBy, TagSortByConstant.CREATE_TIME).trim();
        if (!TagSortByConstant.CREATE_TIME.equals(sortBy) && !TagSortByConstant.LIKES.equals(sortBy)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "暂不支持该排序方式: " + sortBy);
        }
        return sortBy;
    }

    /**
     * 验证创建时间游标分页参数的完整性
     * 验证逻辑：
     * - createTime 游标必须同时包含 lastCreateTime 和 lastId
     * - 或者两者都为 null（表示第一页）
     * - 其他情况视为参数不完整
     *
     * @param queryDTO 查询参数对象
     * @throws ClientException 当分页参数不完整时抛出
     */
    public static void validateCreateTimeCursor(TagFilterQueryDTO queryDTO) {
        boolean hasCursor = queryDTO.getLastCreateTime() != null && queryDTO.getLastId() != null;
        boolean noCursor = queryDTO.getLastCreateTime() == null && queryDTO.getLastId() == null;
        if (!hasCursor && !noCursor) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "createTime 分页参数不完整");
        }
    }


    /**
     * 验证点赞数游标分页参数的完整性
     * 验证逻辑：
     * - likes 游标必须同时包含 lastLikes 和 lastId
     * - 或者两者都为 null（表示第一页）
     * - 其他情况视为参数不完整
     *
     * @param queryDTO 查询参数对象
     * @throws ClientException 当分页参数不完整时抛出
     */
    public static void validateLikesCursor(TagFilterQueryDTO queryDTO) {
        boolean hasCursor = queryDTO.getLastLikes() != null && queryDTO.getLastId() != null;
        boolean noCursor = queryDTO.getLastLikes() == null && queryDTO.getLastId() == null;
        if (!hasCursor && !noCursor) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "likes 分页参数不完整");
        }
    }

    /**
     * 构建按创建时间排序的分页对象
     * 功能说明：
     * - 将查询结果封装到 TagCursorPageVO 中
     * - 提取最后一条记录的 createTime 和 id 作为下一页游标
     * - 如果记录为空，返回空列表
     *
     * @param records 文章列表（已按创建时间排序）
     * @return TagCursorPageVO<Article> 包含记录和下一页游标的分页对象
     */
    private TagCursorPageVO<Article> buildCreateTimePage(List<Article> records) {
        TagCursorPageVO<Article> page = new TagCursorPageVO<>();
        page.setRecords(records == null ? new ArrayList<>() : records);

        if (records != null && !records.isEmpty()) {
            Article last = records.get(records.size() - 1);
            if (last.getCreateTime() != null) {
                page.setCreateTime(last.getCreateTime().toEpochMilli());
            }
            page.setId(last.getId());
        }
        return page;
    }
}
