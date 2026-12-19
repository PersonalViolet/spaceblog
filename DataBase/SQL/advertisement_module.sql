-- force utf8mb4 connection charset to avoid mojibake
SET NAMES utf8mb4;

CREATE TABLE x_advertisement (
    id BIGINT AUTO_INCREMENT COMMENT '广告ID',
    title VARCHAR(64) COMMENT '广告标题',
    content TEXT COMMENT '广告内容',
    image_url VARCHAR(1024) COMMENT '广告图片URL',
    location VARCHAR(64) COMMENT '广告位置',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，数值越小越靠前',
    status TINYINT DEFAULT 1 COMMENT '广告状态，1=启用，0=禁用',
    link_url VARCHAR(1024) COMMENT '广告链接URL',
    link_text VARCHAR(255) COMMENT '显示在广告上的按钮文字',

    
    admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
    user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
    admin_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 后台',
    user_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 用户端',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
