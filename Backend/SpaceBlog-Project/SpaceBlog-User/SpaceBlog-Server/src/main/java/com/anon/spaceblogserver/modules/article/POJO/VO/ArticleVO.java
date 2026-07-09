package com.anon.spaceblogserver.modules.article.POJO.VO;


import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章简略信息 VO
 * 用于文章列表接口，包含文章基本信息和封面图 URL
 * 但不包含文章内容和标签信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleVO extends Article {
    /**
     * 作者用户名
     */
    private String username;

}
