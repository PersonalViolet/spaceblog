package com.anon.spaceblogserver.modules.tag.mapper;

import com.anon.spaceblogserver.modules.tag.POJO.Entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {

    List<String> searchPublicSlugs(@Param("keyword") String keyword);

    Tag selectBySlug(@Param("slug") String slug);

    /**
     * 按 slug 列表批量查询标签。
     *
     * @param slugs 标签 slug 列表
     * @return 标签列表
     */
    List<Tag> selectBySlugs(@Param("slugs") List<String> slugs);

    int insertTag(Tag tag);

    /**
     * 批量插入标签（已存在 slug 将被忽略）。
     *
     * @param tags 标签列表
     * @return 影响行数
     */
    int insertTagsIgnore(@Param("tags") List<Tag> tags);

    int increaseTagCount(@Param("tagId") Long tagId, @Param("delta") Integer delta);

    /**
     * 按 tagId 列表批量刷新标签关联计数。
     *
     * @param tagIds 标签主键列表
     * @return 影响行数
     */
    int refreshTagCountByIds(@Param("tagIds") List<Long> tagIds);

    /**
     * 逻辑删除单个标签（status = -1）
     *
     * @param tagId 标签主键
     * @return 影响行数
     */
    int logicDeleteById(@Param("tagId") Long tagId);

    /**
     * 逻辑批量删除标签（status = -1）
     *
     * @param tagIds 标签主键列表
     * @return 影响行数
     */
    int logicDeleteBatchByIds(@Param("tagIds") List<Long> tagIds);
}
