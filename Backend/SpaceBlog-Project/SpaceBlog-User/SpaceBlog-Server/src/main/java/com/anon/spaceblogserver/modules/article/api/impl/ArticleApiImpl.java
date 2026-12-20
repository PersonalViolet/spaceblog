package com.anon.spaceblogserver.modules.article.api.impl;

import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;
import com.anon.spaceblogserver.modules.article.api.ArticleApi;
import com.anon.spaceblogserver.modules.article.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ArticleApiImpl implements ArticleApi {

    @Autowired
    private ArticleService articleService;

    @Override
    public List<ArticleWithUsernameVO> getArticlesForEsSync(Instant lastSyncTime, List<Long> failedIds) {
        return articleService.selectArticlesForEsSync(lastSyncTime, failedIds);
    }

    @Override
    public List<Long> getPublicIds(List<Long> ids) {
        return articleService.getPublicIds(ids);
    }
}
