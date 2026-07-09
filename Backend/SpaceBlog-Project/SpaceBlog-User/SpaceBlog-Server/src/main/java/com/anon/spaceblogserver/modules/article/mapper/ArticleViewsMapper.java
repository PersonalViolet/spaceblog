package com.anon.spaceblogserver.modules.article.mapper;

import com.anon.spaceblogserver.modules.article.POJO.DTO.ArticleIdsWithUserIdsDTO;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleViewsMapper {

    int batchInsertArticleView(@Param("articleIdsWithUserIds")List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIdsDTOList);

    List<ArticleView> selectArticleViewsByListOfArticleIdsWithUserIds(@Param("articleIdsWithUserIds") List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIds);
}
