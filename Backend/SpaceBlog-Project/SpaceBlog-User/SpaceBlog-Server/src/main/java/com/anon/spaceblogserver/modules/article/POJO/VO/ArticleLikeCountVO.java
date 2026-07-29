package com.anon.spaceblogserver.modules.article.POJO.VO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleLikeCountVO {

    private Long articleId;
    private Long likeCount;
}
