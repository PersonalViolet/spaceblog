package com.anon.spaceblogserver.modules.article.scheduler;

import com.anon.spaceblogserver.modules.article.service.ArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class VoteSyncScheduler {

    private final ArticleService articleService;
    public VoteSyncScheduler(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000) // 每五分钟执行一次
    public void syncVote() {
        log.info("开始执行评论点赞同步任务...");
        Boolean result = articleService.syncVote();
        log.info("评论点赞同步任务执行完成。");
    }

    @Scheduled(fixedRate = 5 * 60 * 1000) // 每五分钟执行一次
    public void syncLikeAndStar() {
        log.info("开始执行文章点赞/收藏同步任务...");
        Boolean result = articleService.syncLikeAndStar();
        log.info("文章点赞/收藏同步任务执行完成。");
    }
}
