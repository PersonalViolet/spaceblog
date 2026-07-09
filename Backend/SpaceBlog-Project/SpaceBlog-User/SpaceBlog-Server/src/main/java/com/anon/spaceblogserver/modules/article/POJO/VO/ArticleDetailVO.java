package com.anon.spaceblogserver.modules.article.POJO.VO;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 文章详情 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailVO {
    /**
     * 是否是作者
     */
    private Boolean isOwner;

    /**
     * 标签列表
     */
    private List<TagVO> tagVOs;

    /**
     * 文章块列表
     */
    private List<ArticleBlockVO> articleBlockVO;

    /**
     * 文章
     */
    private Article article;
}
