-- force utf8mb4 connection charset to avoid mojibake
SET NAMES utf8mb4;

CREATE TABLE x_tag (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  slug VARCHAR(120) NOT NULL,      -- 规范化后用于唯一判断（小写、去空格等）
  count INT DEFAULT 0,
  status TINYINT DEFAULT 0 COMMENT '标签状态：0 -> 审核中，1 -> 可见， -1 -> 不可见', 

  admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
  user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
  UNIQUE KEY uq_tag_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='tag表';
