package com.anon.spaceblogserver.modules.tag.service;

import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;

import java.util.List;

/**
 *  标签服务接口，提供标签的增删改查功能以及按标签过滤内容的功能。
 * 设计说明：
 * 1.主要负责Tag表的操作，中间表的操作通过调用TagRelationService实现，保持职责单一。
 */
public interface TagService {

    List<String> searchTags(String keyword);

    /**
     * 保存标签（新增或更新）
     * 并建立某表记录与标签记录的关联关系
     * @param Id    表记录Id（如文章Id、用户Id等）
     * @param inputTagName  输入的标签名称(未经过处理的原始标签名称)
     * @return  true-保存成功，false-保存失败（如标签名称过长、标签数量超过限制等）
     */
    default Boolean saveTag(Long Id, String inputTagName) {
        return saveTag(TagTargetTypeConstant.ARTICLE.getCode(), Id, inputTagName);
    }

    /**
     * 保存标签（新增或更新）并按 targetType 绑定关系。
     * 当前支持 article，后续可扩展 user/video。
     */
    Boolean saveTag(String targetType, Long targetId, String inputTagName);

    /**
     * 批量保存标签。自动从登录上下文获取当前用户 ID。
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
    Boolean batchSaveTag(String targetType, Long targetId, List<String> inputName);

    /**
     * 批量保存标签（指定用户 ID）。
     * 与 {@link #batchSaveTag(String, Long, List)} 逻辑一致，但使用传入的 userId 而非从登录上下文获取。
     * 当 userId 为 null 时，新建标签不会写入 userCreateBy。
     *
     * @param targetType 目标类型（如 article、user、video）
     * @param targetId   目标实体主键
     * @param inputName  标签名称列表
     * @param userId     操作用户 ID，可为 null（系统操作）
     * @return true-处理成功（包括inputName为空），false-发生非法输入或处理失败
     */
    Boolean batchSaveTag(String targetType, Long targetId, List<String> inputName, Long userId);

    /**
     * 逻辑删除单个标签（将 status 更新为 -1）。
     *
     * @param tagId 标签主键
     * @return true-删除成功，false-删除失败
     */
    Boolean deleteTag(Long tagId);

    /**
     * 逻辑批量删除标签（将 status 批量更新为 -1）。
     *
     * @param tagIds 标签主键列表
     * @return true-批量删除成功，false-批量删除失败
     */
    Boolean batchDeleteTag(List<Long> tagIds);


    /**
     * 按标签过滤内容（游标分页）。
     * 当前默认实现 article，后续可扩展 user/video。
     */
    TagCursorPageVO<?> filterByTag(TagFilterQueryDTO queryDTO);

    /**
     * 根据目标类型和目标Id获取标签列表(中间表的TagId以及displayName)。
     * @param targetType    目标类型（如 article、user、video）
     * @param targetId      目标实体主键
     * @return      标签列表（包含TagId和displayName），如果没有标签则返回空列表
     */
    List<TagVO> getTagVOsByTargetId(String targetType, Long targetId);


}
