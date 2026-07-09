package com.anon.spaceblogserver.modules.article.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommentVoteCountDTO {
    private Long commentId;
    private Long likeCount;
    private Long dislikeCount;
}
