package com.anon.spaceblogserver.modules.tag.service.impl;

import com.anon.common.constant.HttpStatus;
import com.anon.common.exception.ClientException;
import com.anon.common.exception.ServerException;
import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.Entity.Tag;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import com.anon.spaceblogserver.modules.tag.constants.TagRelationStrategyConstant;
import com.anon.spaceblogserver.modules.tag.constants.TagStatusConstant;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;
import com.anon.spaceblogserver.modules.tag.mapper.TagMapper;
import com.anon.spaceblogserver.modules.tag.relationstrategy.TagRelationStrategy;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.anon.spaceblogserver.modules.tag.utils.NormalizeAndValidateUtil.*;
import static com.anon.spaceblogserver.modules.tag.constants.TagValidationConstant.*;

@Slf4j
@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public List<String> searchTags(String keyword) {
        if (StringUtils.isBlank(keyword)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "搜索关键词不能为空");
        }
        String slug = normalizeSlug(keyword);
        if (StringUtils.isBlank(slug) || slug.length() > MAX_SLUG_LENGTH) {
            return List.of();
        }
        return tagMapper.searchPublicSlugs(slug);
    }

    @Autowired
    private UserReadApi userReadApi;

    // 注入所有的 TagRelationStrategy 实现类
    @Autowired
    private Map<String, TagRelationStrategy> strategyMap;

    // 类型到策略的映射关系
    private final Map<String, TagRelationStrategy> typeStrategyMap = new HashMap<>();

    @PostConstruct
    private void initStrategies() {
        // 初始化标签关系策略
        // 遍历 Spring 注入的 strategyMap，根据 Bean 名称提取 targetType，并建立 typeStrategyMap 映射关系，typeStrategyMap 的 key 是 targetType（如 article、user、video），value 是对应的 TagRelationStrategy 实现类
        strategyMap.forEach((beanName, strategy) -> {
            String rawTargetType = extractTargetType(beanName);
            TagTargetTypeConstant targetType = TagTargetTypeConstant.fromCode(rawTargetType);
            if (targetType == null) {
                log.warn("忽略未知标签策略：beanName={}, targetType={}", beanName, rawTargetType);
                return;
            }
            typeStrategyMap.put(targetType.getCode(), strategy);
            log.info("注册标签策略：{} -> {}", targetType.getCode(), beanName);
        });
    }

    /**
     * 提取 Bean 名称中的类型
     *
     * @param beanName Spring Bean 的名称，通常是类名首字母小写的形式
     * @return 从 Bean 名称中提取的类型字符串（如 "article"、"user"、"video"）
     */
    private String extractTargetType(String beanName) {
        // 从 Bean 名称中提取类型：articleTagRelationStrategy -> article
        return beanName.replace(TagRelationStrategyConstant.TAG_RELATION_STRATEGY, "")
                .toLowerCase();
    }

    /**
     * 保存标签（新增或更新）
     * 并建立某表记录与标签记录的关联关系
     *
     * @param targetType   表记录类型（如 article、user、video 等）
     * @param targetId     表记录Id（如文章Id、用户Id等）
     * @param inputTagName 输入的标签名称(未经过处理的原始标签名称)
     * @return true-操作成功，false-操作失败（如标签名称过长、标签数量超过限制等）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveTag(String targetType, Long targetId, String inputTagName) {
        // 1.优先通过枚举校验并标准化 targetType
        TagTargetTypeConstant targetTypeEnum = TagTargetTypeConstant.fromCode(targetType);
        if (targetTypeEnum == null || targetId == null) {
            return false;
        }
        String normalizedTargetType = targetTypeEnum.getCode();

        // 2.根据normalizedTargetType获取标签关系策略
        TagRelationStrategy tagRelationStrategy = typeStrategyMap.get(normalizedTargetType);
        if (tagRelationStrategy == null) {
            return false;
        }


        // 4.规范化名称，生成displayName、生成 slug，并验证合法性
        String displayName = normalizeDisplayName(inputTagName);
        if (displayName == null || displayName.length() > MAX_DISPLAY_NAME_LENGTH) {
            return false;
        }

        String slug = normalizeSlug(displayName);
        if (StringUtils.isBlank(slug) || slug.length() > MAX_SLUG_LENGTH) {
            return false;
        }

        // 查询标签
        Tag tag = tagMapper.selectBySlug(slug);
        if (tag == null) {
            // 创建标签，并发场景下可能会有重复创建，createTag 方法内部会捕获唯一键冲突异常并回查已存在的标签
            tag = createTag(slug);
        }
        // 创建/并发获取到的标签失败
        if (tag == null || tag.getId() == null) {
            return false;
        }

        // 建立关联关系
        return tagRelationStrategy.bind(targetId, tag.getId(), displayName);
    }

    /**
     * 批量保存标签。
     * 设计说明：
     * 1.默认targetId对应的目标实体必须存在/预存在(如创建文章已成功，但@Transactional注解未提交)
     * 2.该方法会校验targetType是否合法
     * 3.该方法负责处理用户输入的多个标签名称，进行标准化、去重、批量查询/创建标签，并最终批量绑定关系。标签在Tag表中不存在时触发创建标签，已存在则复用标签
     * 适用场景：
     * - 创建/编辑文章时，用户一次性输入多个标签，调用该方法批量处理标签和关系绑定
     * @param targetType 目标类型（如 article、user、video）
     * @param targetId 目标实体主键
     * @param inputName 标签名称列表
     * @return true-处理成功（包括inputName为空），false-发生非法输入或处理失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSaveTag(String targetType, Long targetId, List<String> inputName) {
        Long userId = safeGetCurrentUserId();
        if (userId == null) {
            log.warn("当前用户未登录，无法创建标签");
            return false;
        }
        return batchSaveTag(targetType, targetId, inputName, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSaveTag(String targetType, Long targetId, List<String> inputName, Long userId) {
        // 1.优先通过枚举校验并标准化 targetType
        TagTargetTypeConstant targetTypeEnum = TagTargetTypeConstant.fromCode(targetType);
        if (inputName == null || inputName.isEmpty()){
            // 输入参数为空，直接返回成功
            return true;
        }
        if (targetTypeEnum == null || targetId == null ) {
            return false;
        }
        String normalizedTargetType = targetTypeEnum.getCode();

        // 2.根据 targetType 获取标签关系策略
        TagRelationStrategy tagRelationStrategy = typeStrategyMap.get(normalizedTargetType);
        if (tagRelationStrategy == null) {
            return false;
        }

        // 3.批量标准化用户输入的标签，并按 slug 去重（同 slug 以后出现的 displayName 覆盖前者）
        // 例如用户输入了["Java ", " java", "JAVA  ", "Python"]，经过标准化后 slugDisplayNameMap 为： {"java" -> "JAVA", "python" -> "Python"}
        Map<String, String> slugDisplayNameMap = new LinkedHashMap<>();
        for (String rawTagName : inputName) {
            String displayName = normalizeDisplayName(rawTagName);
            if (displayName == null || displayName.length() > MAX_DISPLAY_NAME_LENGTH) {
                return false;
            }

            String slug = normalizeSlug(displayName);
            if (StringUtils.isBlank(slug) || slug.length() > MAX_SLUG_LENGTH) {
                return false;
            }
            slugDisplayNameMap.put(slug, displayName);
        }

        if (slugDisplayNameMap.isEmpty()) {
            return false;
        }

        // 4.批量查询已有标签, 并构建 slug -> Tag 的映射，减少后续创建标签时的重复查询
        // slugs 为用户输入标签经过标准化后的 slug 列表
        List<String> slugs = new ArrayList<>(slugDisplayNameMap.keySet());
        List<Tag> existingTags = tagMapper.selectBySlugs(slugs);
        // 构建 slug -> Tag 的映射，slugTagMap 目前只包含在DB中已存在的标签
        Map<String, Tag> slugTagMap = new HashMap<>();
        for (Tag tag : existingTags) {
            slugTagMap.put(tag.getSlug(), tag);
        }

        // 5.批量创建不存在的标签（单条批量 SQL），创建完后重新查询获取所有标签的 id，更新 slug -> Tag 的映射，确保后续关系绑定使用正确的 tagId
        // 如果没有不存在的标签，missingTags 列表将为空，跳过批量插入和重新查询以更新slugTagMap步骤，slugTagMap 仍然包含用户输入标签对应的 Tag 对象（从数据库查询获得）
        List<Tag> missingTags = new ArrayList<>();
        Instant now = Instant.now();
        // 遍历用户输入的 slug 列表，找出数据库中不存在的标签，数据库中不存在的标签放入 missingTags 列表，最后批量插入
        for (String slug : slugs) {
            if (!slugTagMap.containsKey(slug)) {
                Tag tag = new Tag();
                tag.setSlug(slug);
                tag.setCount(0);
                tag.setStatus(0);
                tag.setCreateTime(now);
                tag.setStatus(TagStatusConstant.VISIBLE);
                if (userId != null) {
                    tag.setUserCreateBy(userId);
                }
                missingTags.add(tag);
            }
        }

        if (!missingTags.isEmpty()) {
            // 批量插入缺失的标签，insertTagsIgnore 方法会忽略重复的 slug 插入，确保并发安全
            tagMapper.insertTagsIgnore(missingTags);

            // 重新查询，拿到所有 slug 对应的 tagId
            List<Tag> allTags = tagMapper.selectBySlugs(slugs);
            // 清空slugTagMap，重新构建包含新创建标签的 slug -> Tag 映射
            slugTagMap.clear();
            for (Tag tag : allTags) {
                slugTagMap.put(tag.getSlug(), tag);
            }
        }

        // 7.构建批量绑定参数：tagId -> displayName
        // displayName 为用户输入的原始标签名称经过displayName标准化后的结果，tagId 从数据库查询获得
        Map<Long, String> relationMap = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : slugDisplayNameMap.entrySet()) {
            Tag tag = slugTagMap.get(entry.getKey());
            if (tag == null || tag.getId() == null) {
                return false;
            }
            relationMap.put(tag.getId(), entry.getValue());
        }

        // 8.批量绑定关系（由策略实现批量 SQL，交给TagRelationStrategy层处理）
        if (relationMap.isEmpty()) {
            return false;
        }
        return tagRelationStrategy.batchBind(targetId, relationMap);
    }

    /**
     * 逻辑删除单个标签。
     * 删除规则：不做物理删除，仅将 status 更新为 -1。
     *
     * @param tagId 标签主键
     * @return true-删除成功，false-删除失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteTag(Long tagId) {
        if (tagId == null) {
            return false;
        }
        return tagMapper.logicDeleteById(tagId) > 0;
    }

    /**
     * 逻辑批量删除标签。
     * 删除规则：不做物理删除，仅将 status 批量更新为 -1。
     *
     * @param tagIds 标签主键列表
     * @return true-全部删除成功，false-批量删除失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteTag(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return false;
        }
        return tagMapper.logicDeleteBatchByIds(tagIds) == tagIds.size();
    }

    @Override
    public TagCursorPageVO<?> filterByTag(TagFilterQueryDTO queryDTO) {
        if (queryDTO == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求参数不能为空");
        }

        TagTargetTypeConstant targetTypeEnum = TagTargetTypeConstant.fromCode(queryDTO.getTargetType());
        if (targetTypeEnum == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "暂不支持该目标类型: " + queryDTO.getTargetType());
        }
        String normalizedTargetType = targetTypeEnum.getCode();

        String displayName = normalizeDisplayName(queryDTO.getTag());
        if (StringUtils.isBlank(displayName)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "标签不能为空");
        }

        String slug = normalizeSlug(displayName);
        if (StringUtils.isBlank(slug) || slug.length() > MAX_SLUG_LENGTH) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "标签不合法");
        }

        TagRelationStrategy tagRelationStrategy = typeStrategyMap.get(normalizedTargetType);
        if (tagRelationStrategy == null) {
            throw new ClientException(HttpStatus.ERROR, "标签策略未找到: " + normalizedTargetType);
        }
        return tagRelationStrategy.filterEntitiesByTag(queryDTO);
    }

    @Override
    public List<TagVO> getTagVOsByTargetId(String targetType, Long targetId) {
        TagTargetTypeConstant tagTargetTypeEnum = TagTargetTypeConstant.fromCode(targetType);// 校验 targetType 合法性
        if (tagTargetTypeEnum == null || targetId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "输入的目标类型格式错误或目标ID不能为空");
        }
        String normalizedTargetType = tagTargetTypeEnum.getCode();
        // 2.根据 targetType 获取标签关系策略
        TagRelationStrategy tagRelationStrategy = typeStrategyMap.get(normalizedTargetType);
        if (tagRelationStrategy == null) {
            throw new ServerException(HttpStatus.ERROR, "标签策略未找到: " + normalizedTargetType);
        }
        // 3.调用策略方法获取标签列表
        return tagRelationStrategy.getTagVOsByTargetId(targetId);

    }


    /**
     * 创建新标签
     * 处理流程：
     * 1. 初始化标签对象（slug、count=0、status=0、createTime=当前时间）
     * 2. 尝试获取当前登录用户 ID 作为创建者
     * 3. 插入数据库
     * 4. 捕获唯一键冲突异常（并发场景），回查已存在的标签
     *
     * @param slug 标签的 slug 标识
     * @return Tag 创建的标签对象，如果失败返回 null 或已存在的标签
     */
    private Tag createTag(String slug) {
        Tag tag = new Tag();
        tag.setSlug(slug);
        tag.setCount(0);
        tag.setStatus(TagStatusConstant.VISIBLE);
        tag.setCreateTime(Instant.now());

        Long currentUserId = safeGetCurrentUserId();
        if (currentUserId != null) {
            tag.setUserCreateBy(currentUserId);
        }

        try {
            int rows = tagMapper.insertTag(tag);
            if (rows <= 0) {
                return null;
            }
            return tag;
        } catch (Exception ex) {
            // 并发下可能出现 slug 唯一键冲突，回查后继续流程
            log.info("插入标签发生并发冲突，回查slug={}，msg={}", slug, ex.getMessage());
            return tagMapper.selectBySlug(slug);
        }
    }

    /**
     * 安全地获取当前登录用户 ID
     * 设计说明：
     * - 调用 userReadApi 获取当前用户 ID
     * - 捕获所有异常（如未登录、token 过期等）
     * - 失败时返回 null
     *
     * @return Long 当前用户 ID，获取失败时返回 null
     */
    private Long safeGetCurrentUserId() {
        try {
            return userReadApi.getCurrentUserId();
        } catch (Exception ex) {
            log.debug("获取当前用户ID失败，忽略并继续，msg={}", ex.getMessage());
            return null;
        }
    }
}
