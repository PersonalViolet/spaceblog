-- =====================================================
-- 文章 Markdown 格式支持 — 数据库迁移脚本
-- 说明：扩展 x_article 表的 content_format 枚举值，
--       新建 x_article_content 表存储 Markdown 原文。
-- =====================================================

-- 1. 扩展 content_format 枚举，新增 'markdown'
ALTER TABLE x_article
    MODIFY COLUMN content_format ENUM ('blocks', 'json', 'markdown') NOT NULL DEFAULT 'blocks';

-- 2. 新建 Markdown 内容表（与 x_article 一对一）
CREATE TABLE IF NOT EXISTS x_article_content
(
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    article_id  BIGINT UNSIGNED NOT NULL COMMENT '关联文章ID',
    content_md  LONGTEXT        NOT NULL COMMENT 'Markdown 原始内容',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_id (article_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='文章 Markdown 内容表';
