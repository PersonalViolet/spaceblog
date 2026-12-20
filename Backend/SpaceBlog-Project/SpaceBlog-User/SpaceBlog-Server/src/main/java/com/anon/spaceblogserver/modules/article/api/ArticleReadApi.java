package com.anon.spaceblogserver.modules.article.api;

import com.anon.spaceblogserver.modules.article.POJO.VO.ArticleWithUsernameVO;

import java.time.Instant;
import java.util.List;

/**
 * 文章模块只读 API（供其他模块跨模块调用）
 */
public interface ArticleReadApi {

    /**
     * 查询需要同步到 ES 的文章（增量 + 失败重试）
     *
     * @param lastSyncTime 上次同步时间
     * @param failedIds    上次同步失败的文章 ID（可为空）
     * @return 包含 username 的文章列表
     */
    List<ArticleWithUsernameVO> getArticlesForEsSync(Instant lastSyncTime, List<Long> failedIds);

    List<Long> getPublicIds(List<Long> ids);
}
