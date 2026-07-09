package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleIdsWithUserIdsDTO {
    private Long articleId;
    private Long userId;
}
