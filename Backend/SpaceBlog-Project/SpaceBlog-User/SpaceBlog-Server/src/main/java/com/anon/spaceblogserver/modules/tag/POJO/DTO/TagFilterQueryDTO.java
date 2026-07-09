package com.anon.spaceblogserver.modules.tag.POJO.DTO;

import com.anon.spaceblogserver.modules.tag.constants.TagSortByConstant;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class TagFilterQueryDTO {

    /**
     * 查询目标类型，默认 article。预留 user/video 等扩展。
     */
    private String targetType = TagTargetTypeConstant.ARTICLE.getCode();

    /**
     * 标签名称（前端输入值）
     */
    private String tag;

    /**
     * 排序方式：createTime / likes
     */
    private String sortBy = TagSortByConstant.CREATE_TIME;

    /**
     * 每页数量，默认 10
     */
    private Integer limit = 10;

    /**
     * createTime 排序游标：上一页最后一条记录的创建时间（毫秒）
     */
    private Long lastCreateTime;

    /**
     * likes 排序游标：上一页最后一条记录的点赞数
     */
    private Long lastLikes;

    /**
     * 上一页最后一条记录的主键
     */
    private Long lastId;

//    /**
//     * 标准化标签tag转换为 displayName
//     * 处理规则：
//     * 1. 去除首尾空白字符
//     * 2. 将连续空白字符替换为单个空格
//     * 3. 如果结果为空字符串，变成 null
//     */
//    public Boolean normalizeDisplayName() {
//        if (StringUtils.isBlank(tag)) {
//            return null;
//        }
//        String displayName = tag.trim().replaceAll("\\s+", " ");
//        tag = displayName.isEmpty() ? null : displayName;
//        return true;
//    }
//
//    /**
//     * 将显示名称转换为 slug 格式
//     * 转换规则：
//     * 1. 转换为小写（使用 Locale.ROOT 保证一致性）
//     * 2. 空格替换为连字符（-）
//     * 3. 多个连续连字符压缩为单个
//     * 4. 移除开头和结尾的连字符
//     * 5. 如果结果为空， null
//     * @return String slug 格式的标签标识，非法输入返回 null
//     */
//    public Boolean normalizeSlug() {
//        if (StringUtils.isBlank(tag)) {
//            return null;
//        }
//        String slug = tag.trim().toLowerCase().replaceAll("\\s+", "-");
//        tag = slug.isEmpty() ? null : slug;
//        return true;
//    }
}
