package com.anon.spaceblogserver.modules.tag.relationstrategy;

import com.anon.spaceblogserver.modules.tag.POJO.DTO.TagFilterQueryDTO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagCursorPageVO;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;

import java.util.List;
import java.util.Map;

/**
 * 标签关系策略接口
 * 设计说明：
 * 1.主要负责标签与目标实体（如文章、用户等）的中间表操作，保持职责单一。
 */
public interface TagRelationStrategy {

    /**
     * 绑定标签到目标实体
     */
    boolean bind(Long targetId, Long tagId, String displayName);

//    /**
//     * 检查目标实体是否存在
//     */
//    boolean exists(Long targetId);

    /**
     * 批量绑定标签到目标实体。
     * 默认实现为逐条绑定，具体策略可覆写为单条批量 SQL 实现。
     *
     * @param targetId 目标实体主键
     * @param tagDisplayNameMap 键为 tagId，值为 displayName
     * @return true-全部成功，false-存在失败
     */
    default boolean batchBind(Long targetId, Map<Long, String> tagDisplayNameMap) {
        if (targetId == null || tagDisplayNameMap == null || tagDisplayNameMap.isEmpty()) {
            return false;
        }
        for (Map.Entry<Long, String> entry : tagDisplayNameMap.entrySet()) {
            if (!bind(targetId, entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    TagCursorPageVO<?> filterEntitiesByTag(TagFilterQueryDTO queryDTO);

    /**
     * 根据目标实体主键获取关联的标签信息列表。
     * @param targetId  目标实体主键
     * @return  标签信息列表，包含 tagId 和 displayName
     */
    List<TagVO> getTagVOsByTargetId(Long targetId);
}
