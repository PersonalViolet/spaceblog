package com.anon.spaceblogserver.modules.article.POJO.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleStarCountVO {
    private Long articleId;
    private Long starCount;
}
