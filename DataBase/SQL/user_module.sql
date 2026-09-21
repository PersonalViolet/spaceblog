-- force utf8mb4 connection charset to avoid mojibake
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS x_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    account VARCHAR(50) NOT NULL UNIQUE COMMENT '账号（唯一登录凭证）',
    password VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    email VARCHAR(255) DEFAULT NULL COMMENT '邮箱地址',
    registerKey VARCHAR(255) DEFAULT NULL COMMENT '注册密钥',
    version INT DEFAULT 0 COMMENT '版本号，用于乐观锁控制',


    admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
    user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
    admin_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 后台',
    user_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 用户端',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS x_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码（如ROLE_ADMIN, ROLE_USER）',
    role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',

    admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
    user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
    admin_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 后台',
    user_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 用户端',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS x_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    perm_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码（如blog:write, user:delete）',
    perm_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',

    admin_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 后台',
    user_create_by BIGINT DEFAULT NULL COMMENT '创建人ID -- 用户端',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
    admin_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 后台',
    user_update_by BIGINT DEFAULT NULL COMMENT '更新人ID -- 用户端',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

CREATE TABLE IF NOT EXISTS x_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID'


) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

CREATE TABLE IF NOT EXISTS x_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID'

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限关联表';

-- 初始角色数据：用户端注册时通过 RoleConstants.ROLE_CODE_DEFAULT_USER 自动分配
-- INSERT IGNORE 保证重复执行不报错（role_code 有唯一约束）
INSERT IGNORE INTO x_role (role_code, role_name, status, remark) VALUES
    ('ROLE_DEFAULT_USER', '默认用户', 1, '系统默认角色，用户注册后自动分配');
INSERT IGNORE INTO x_role_permission (id, role_id, permission_id) VALUES (1, 1, 1);
INSERT INTO x_permission (id, perm_code, perm_name, status, admin_create_by, user_create_by, create_time, admin_update_by, user_update_by, update_time, remark) VALUES (1, 'user:default', '普通用户默认权限', 1, null, null, sysdate(), null, null, sysdate(), null);



CREATE TABLE IF NOT EXISTS x_user_profiles (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '关联的用户ID',
  username VARCHAR(255) NOT NULL COMMENT '用户名',
  account VARCHAR(255) DEFAULT NULL COMMENT '账号',
  email VARCHAR(255) DEFAULT NULL COMMENT '邮箱',
  intro TEXT DEFAULT NULL COMMENT '个人简介',
  avatar_url VARCHAR(1024) DEFAULT NULL COMMENT '头像URL',
  article_count INT NOT NULL DEFAULT 0 COMMENT '文章数量',
  star_count INT NOT NULL DEFAULT 0 COMMENT '收藏数量',
  like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数量',
  followers_count INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '粉丝数（被关注次数）',
  following_count INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '关注数（主动关注的人数）',
  PRIMARY KEY (id),
  INDEX idx_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户资料表';

CREATE TABLE IF NOT EXISTS x_user_follow (
  user_id BIGINT UNSIGNED NOT NULL COMMENT '被关注者',
  follower_id BIGINT UNSIGNED NOT NULL COMMENT '关注者',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1=关注,0=已取消关注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
  PRIMARY KEY (user_id, follower_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注表';




CREATE TABLE IF NOT EXISTS x_user_message (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '消息归属的用户ID',
  sender_id BIGINT NOT NULL COMMENT '发送消息的用户ID，-1表示系统消息',
  is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0未读，1已读',
  message_type VARCHAR(50) NOT NULL COMMENT '消息类型',
  target_type VARCHAR(50) DEFAULT NULL COMMENT '关联目标类型',
  target_id BIGINT DEFAULT NULL COMMENT '消息关联的目标ID',
  title VARCHAR(255) NOT NULL COMMENT '消息标题',
  content TEXT NOT NULL COMMENT '消息内容',
  extra JSON DEFAULT NULL COMMENT '扩展字段，存储各类型特有数据',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（UTC）',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（UTC）',
  PRIMARY KEY (id),
  INDEX idx_user_id (user_id),
  INDEX idx_sender_id (sender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户消息表';



