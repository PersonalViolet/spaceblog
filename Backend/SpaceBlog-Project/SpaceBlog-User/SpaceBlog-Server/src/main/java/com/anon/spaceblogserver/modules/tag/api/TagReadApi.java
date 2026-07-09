package com.anon.spaceblogserver.modules.tag.api;

import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;

public interface TagReadApi {


    /**
     * 保存标签（新增或更新）
     * 并建立某表记录与标签记录的关联关系
     * @param Id    表记录Id（如文章Id、用户Id等）
     * @param inputTagName  输入的标签名称(未经过处理的原始标签名称)
     * @return  true-操作成功，false-操作失败（如标签名称过长、标签数量超过限制等）
     */
    default Boolean saveTag(Long Id, String inputTagName) {
        return saveTag(TagTargetTypeConstant.ARTICLE.getCode(), Id, inputTagName);
    }

    /**
     * 保存标签（新增或更新）并按 targetType 绑定关系。
     */
    Boolean saveTag(String targetType, Long targetId, String inputTagName);
}
