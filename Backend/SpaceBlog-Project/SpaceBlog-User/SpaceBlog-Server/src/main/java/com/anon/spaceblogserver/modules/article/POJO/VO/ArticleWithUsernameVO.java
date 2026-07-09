package com.anon.spaceblogserver.modules.article.POJO.VO;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ArticleWithUsernameVO extends Article {
    private String username;
}
