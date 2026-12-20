-- force utf8mb4 connection charset to avoid mojibake
SET NAMES utf8mb4;

-- 文章主表 采用Block方式存储
CREATE TABLE IF NOT EXISTS x_article (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL COMMENT '标题',
  summary VARCHAR(500) DEFAULT NULL COMMENT '概要',
  cover_asset_id BIGINT UNSIGNED DEFAULT NULL COMMENT '可选封面图引用 assets.id',
  cover_asset_url VARCHAR(1024) DEFAULT NULL COMMENT '封面图 URL',
  likes BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
  stars BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '收藏数',
  views BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '浏览量',
  deleted_at DATETIME DEFAULT NULL COMMENT '作者软删除时间（UTC）',
  is_show TINYINT NOT NULL DEFAULT 1 COMMENT '是否显示,0=隐藏,1=显示',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0=draft,1=published,2=archived',
  content_format ENUM('blocks','json', 'markdown') NOT NULL DEFAULT 'blocks',
  content_json JSON DEFAULT NULL COMMENT '备用：存放编辑器导出的 JSON（可选,暂时无用）',    
  version INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  published_at DATETIME DEFAULT NULL COMMENT '发表时间',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',

  admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
  user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
  admin_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 后台',
  user_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 用户端',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',

  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 块表（按 seq 排序以保持位置）
CREATE TABLE IF NOT EXISTS x_article_blocks (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  article_id BIGINT UNSIGNED NOT NULL,
  seq INT NOT NULL COMMENT '顺序索引,从0开始', -- 顺序索引（从0开始或1开始）
  block_type VARCHAR(30) NOT NULL,
  -- 如果是段落/富文本，可以存纯文本或
  text LONGTEXT DEFAULT NULL,
  -- 如果是图片块，引用资产表
  article_asset_id BIGINT UNSIGNED DEFAULT NULL,
  -- 一些可配的显示元数据（对齐、宽度、caption 等）
  -- meta JSON DEFAULT NULL,

  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 新建 Markdown 内容表（与 x_article 一对一）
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


-- 资产表（存图片/附件的元信息；文件实际保存在对象存储）
CREATE TABLE IF NOT EXISTS x_article_assets (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  admin_user_id BIGINT UNSIGNED DEFAULT NULL COMMENT '上传用户ID -- 后台',
  url VARCHAR(1024) NOT NULL,        -- 公网或 CDN 地址
  -- mime VARCHAR(128) DEFAULT NULL,
  -- width INT DEFAULT NULL,
  -- height INT DEFAULT NULL,
  -- file_size INT DEFAULT NULL, -- bytes
  alt_text VARCHAR(255) DEFAULT NULL COMMENT '当图片没显示出来时的信息',
  -- caption TEXT DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL,

  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 文章点赞表
CREATE TABLE IF NOT EXISTS x_article_likes (
  article_id BIGINT UNSIGNED NOT NULL COMMENT '被点赞的文章ID',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '点赞用户ID',

  -- 点赞状态（便于将来支持取消点赞而非物理删除）
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1=已点赞, 0=已取消',

  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '状态更新时间',

  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',

  PRIMARY KEY (article_id, user_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 文章收藏表（状态表）
CREATE TABLE IF NOT EXISTS x_article_stars (

  article_id BIGINT UNSIGNED NOT NULL COMMENT '被收藏的文章ID',
  user_id    BIGINT UNSIGNED NOT NULL COMMENT '收藏用户ID',

  status TINYINT NOT NULL DEFAULT 1 COMMENT '1=已收藏, 0=已取消',

  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次收藏时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
               ON UPDATE CURRENT_TIMESTAMP COMMENT '状态更新时间',

  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',

  PRIMARY KEY (article_id, user_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 文章浏览表（行为流水表）                                        
CREATE TABLE IF NOT EXISTS x_article_views (
  article_id BIGINT UNSIGNED NOT NULL COMMENT '被浏览的文章ID',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '浏览用户ID',
  view_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  ip VARCHAR(64) DEFAULT NULL COMMENT '访问IP',
  PRIMARY KEY (user_id, article_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 文章评论表
CREATE TABLE IF NOT EXISTS x_article_comments (
  id BIGINT AUTO_INCREMENT ,
  article_id BIGINT UNSIGNED NOT NULL,            -- 关联的文章
  parent_id BIGINT UNSIGNED NULL,               -- NULL 表示顶级评论；否则是回复
  root_id BIGINT UNSIGNED NULL,                 -- 同一Thread的Root评论 id（便于查询整个Thread）
  user_id BIGINT UNSIGNED NOT NULL,             -- 评论作者
  content TEXT NOT NULL,
  status TINYINT DEFAULT 1,            -- 1=显示,0=用户已删除或历史隐藏,2=待审核,3=管理员禁止展示 等
  like_count INT DEFAULT 0,
  dislike_count INT DEFAULT 0,
  reply_count INT DEFAULT 0, -- 该层孩子的数量
  reply_descendant_count INT DEFAULT 0, -- 该层后代的数量
  version INT DEFAULT 0,               -- 乐观锁（更新时校验）
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 点赞/踩表（每个用户对某条评论的动作）
CREATE TABLE IF NOT EXISTS x_article_comments_votes (
  comment_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  vote TINYINT NOT NULL, -- 1=like, -1=dislike, 0=none
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (comment_id, user_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 评论附件（图片/文件等）
CREATE TABLE IF NOT EXISTS x_article_comments_media (
  id BIGINT AUTO_INCREMENT ,
  comment_id BIGINT NOT NULL,
  media_url VARCHAR(1024) NOT NULL,
  media_type VARCHAR(64),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 举报/审核记录
CREATE TABLE IF NOT EXISTS x_article_comments_report (
  id BIGINT AUTO_INCREMENT ,
  comment_id BIGINT NOT NULL,
  reporter_id BIGINT,
  reason VARCHAR(512),
  status TINYINT DEFAULT 0, -- 0=待处理,1=已处理
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS x_article_tag (
    article_id BIGINT NOT NULL COMMENT '文章ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    display_name VARCHAR(64) COMMENT '保存用户输入样式',
    PRIMARY KEY (article_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='article&tag中间表';


