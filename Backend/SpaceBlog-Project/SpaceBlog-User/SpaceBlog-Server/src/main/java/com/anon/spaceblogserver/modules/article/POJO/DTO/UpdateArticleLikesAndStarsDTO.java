package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateArticleLikesAndStarsDTO {
    private Long articleId;
    private Long likes;
    private Long stars;
}
