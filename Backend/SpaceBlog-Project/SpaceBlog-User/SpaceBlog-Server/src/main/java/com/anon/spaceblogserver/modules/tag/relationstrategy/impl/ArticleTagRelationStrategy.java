package com.anon.spaceblogserver.modules.tag.relationstrategy.impl;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleVO;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import com.anon.spaceblogserver.modules.tag.constants.TagSortByConstant;
import com.anon.spaceblogserver.modules.tag.mapper.ArticleTagMapper;
import com.anon.spaceblogserver.modules.tag.mapper.TagMapper;
import com.anon.spaceblogserver.modules.tag.relationstrategy.TagRelationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.anon.spaceblogserver.modules.tag.constants.TagValidationConstant.*;
import static com.anon.spaceblogserver.modules.tag.utils.NormalizeAndValidateUtil.*;

@Slf4j
@Component
public class ArticleTagRelationStrategy implements TagRelationStrategy {

    @Autowired
    private ArticleTagMapper articleTagMapper;
    @Autowired
    private TagMapper tagMapper;

    @Override
    public boolean bind(Long targetId, Long tagId, String displayName) {
        int insertedRows = articleTagMapper.insertIgnoreRelation(targetId, tagId, displayName);
        if (insertedRows > 0) {
            tagMapper.increaseTagCount(tagId, 1);
            return true;
        }
        articleTagMapper.updateDisplayName(targetId, tagId, displayName);
        return true;
    }

    /**
     * 批量绑定文章标签关系。
     *
     * 实现说明：
     * 1. 使用单条 SQL 完成批量 upsert（插入或更新 displayName）
     * 2. 批量刷新受影响标签的 count 计数，确保计数与关系表一致
     *
     * @param targetId 文章主键
     * @param tagDisplayNameMap 键为 tagId，值为 displayName
     * @return true-执行成功，false-参数非法
     */
    @Override
    public boolean batchBind(Long targetId, Map<Long, String> tagDisplayNameMap) {
        if (targetId == null || tagDisplayNameMap == null || tagDisplayNameMap.isEmpty()) {
            return false;
        }

        articleTagMapper.upsertRelationsBatch(targetId, tagDisplayNameMap);
        tagMapper.refreshTagCountByIds(new ArrayList<>(tagDisplayNameMap.keySet()));
        return true;
    }

    @Override
    public TagCursorPageVO<ArticleVO> filterEntitiesByTag(TagFilterQueryDTO queryDTO) {
        String displayName = normalizeDisplayName(queryDTO.getTag());

        String slug = normalizeSlug(displayName);

        int limit = normalizeLimit(queryDTO.getLimit());
        String sortBy = normalizeSortBy(queryDTO.getSortBy());

        if (TagSortByConstant.CREATE_TIME.equals(sortBy)) {
            validateCreateTimeCursor(queryDTO);

            Instant lastCreateTime = queryDTO.getLastCreateTime() == null
                    ? null
                    : Instant.ofEpochMilli(queryDTO.getLastCreateTime());

            List<ArticleVO> records = articleTagMapper.selectPublishedArticlesByTagAndCreateTime(
                    slug,
                    lastCreateTime,
                    queryDTO.getLastId(),
                    limit
            );
            return buildCreateTimePage(records);
        }

        validateLikesCursor(queryDTO);
        List<ArticleVO> records = articleTagMapper.selectPublishedArticlesByTagAndLikes(
                slug,
                queryDTO.getLastLikes(),
                queryDTO.getLastId(),
                limit
        );
        return buildLikesPage(records);
    }

    @Override
    public List<TagVO> getTagVOsByTargetId(Long targetId) {
        List<TagVO> tagVOS = articleTagMapper.selectArticleTagRelationsByArticleId(targetId);
        log.info("查询文章标签关系，articleId={}, tagVOS={}", targetId, tagVOS);
        return tagVOS;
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
    private TagCursorPageVO<ArticleVO> buildCreateTimePage(List<ArticleVO> records) {
        TagCursorPageVO<ArticleVO> page = new TagCursorPageVO<>();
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


    /**
     * 构建按点赞数排序的分页对象
     * 功能说明：
     * - 将查询结果封装到 TagCursorPageVO 中
     * - 提取最后一条记录的 likes 和 id 作为下一页游标
     * - likes 字段从 String 转换为 Long 类型
     * - 如果记录为空，返回空列表
     *
     * @param records 文章列表（已按点赞数排序）
     * @return TagCursorPageVO<Article> 包含记录和下一页游标的分页对象
     */
    private TagCursorPageVO<ArticleVO> buildLikesPage(List<ArticleVO> records) {
        TagCursorPageVO<ArticleVO> page = new TagCursorPageVO<>();
        page.setRecords(records == null ? new ArrayList<>() : records);

        if (records != null && !records.isEmpty()) {
            Article last = records.get(records.size() - 1);
            page.setLikes(last.getLikes());
            page.setId(last.getId());
        }
        return page;
    }
}
