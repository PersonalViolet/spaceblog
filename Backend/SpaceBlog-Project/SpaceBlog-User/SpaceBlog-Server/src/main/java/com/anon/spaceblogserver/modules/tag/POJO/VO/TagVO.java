package com.anon.spaceblogserver.modules.tag.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagVO {

    private Long tagId;

    private String displayName;

    // 选传，slug是经过处理后的标签名称，适合用于URL等场景
    private String slug;
}
