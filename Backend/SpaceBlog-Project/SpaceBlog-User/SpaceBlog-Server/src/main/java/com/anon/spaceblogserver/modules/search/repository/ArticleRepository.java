package com.anon.spaceblogserver.modules.search.repository;

import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.search.document.ArticleDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * 文章 ES 操作接口
 * 泛型：第一个是实体类，第二个是主键类型
 */
@Repository
public interface ArticleRepository extends ElasticsearchRepository<ArticleDocument, Long> {
    // 基础 CRUD 方法已由父类提供，无需手动实现
}
