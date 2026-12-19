# AGENTS.md

This file provides guidance to Codex (Codex.ai/code) when working with code in this repository.

## 项目概述

SpaceBlog 是一个全栈博客平台，包含管端（后台管理）和用户端（前台博客）两个独立系统。每个系统都拥有独立的前后端应用。

## 项目结构

```
space-blog/
├── Backend/SpaceBlog-Project/       # Spring Boot 父工程
│   ├── SpaceBlog-Admin/             # 管端后台（基于若依框架）
│   │   ├── spaceBlog-admin/         # 启动模块（端口 8080）
│   │   ├── spaceBlog-common/        # 通用模块（注解、基类、工具）
│   │   ├── spaceBlog-framework/     # 框架模块（安全、数据源、Redis）
│   │   ├── spaceBlog-system/        # 系统模块（用户、角色、菜单等业务）
│   │   ├── spaceBlog-quartz/        # 定时任务模块
│   │   └── spaceBlog-generator/     # 代码生成模块
│   └── SpaceBlog-User/              # 用户端后台（自定义架构）
│       ├── SpaceBlog-Server/        # 服务模块（启动入口 + 业务）端口见 application.yml
│       ├── SpaceBlog-Common/        # 通用模块（DTO/Entity/VO、常量、工具类）
│       └── SpaceBlog-Framework/     # 框架模块（安全、Redis、RabbitMQ、OSS 配置）
├── Frontend/
│   ├── Manage-RuoYi-Vue3-SpaceBlog/ # 管端前端（Vue3 + Element Plus，端口 80）
│   └── User-Vue3-SpaceBlog/         # 用户端前端（Vue3 + TypeScript + Element Plus）
├── DataBase/                        # 数据库脚本
│   └── SQL/                         # 建表 SQL（article module.sql, tag.sql, 用户-角色-权限.sql）
├── Jmeter/                          # 压测脚本
├── 流程图/                          # 架构流程图
├── SpaceBlog开发接口文档.md          # 接口文档
├── SpaceBlog接口实现说明文档.md      # 接口实现说明
└── redis目录结构.md                 # Redis 键设计文档
```

## 后端架构要点

### 管端（SpaceBlog-Admin）
- 基于**若依（RuoYi）v3.9.0**框架改造，包名 `com.anon`
- 技术栈：Spring Boot 3.5.4 + MyBatis + Druid + Spring Security + JWT + Redis + SpringDoc
- 数据库 Redis 使用 **db 8**
- 配置文件：`application.yml`（主配置）+ `application-druid.yml`（数据源）
- 启动类：`com.anon.RuoYiApplication`（排除 DataSource 自动配置，使用 Druid 动态数据源）
- Controller 层级：`com.anon.web.controller.{system|monitor|common|tool}`

### 用户端（SpaceBlog-User）
- 自定义架构，包名 `com.anon`
- 技术栈：Spring Boot 3.5.5 + MyBatis + Spring Security + JWT + Redis + Redisson + RabbitMQ + Elasticsearch + LangChain4j + Aliyun OSS
- 数据库 Redis 使用 **db 9**
- 配置文件：`application.yml`（占位符）+ `application-dev.yml`（实际值，gitignored）
- 启动类：`com.anon.spaceblogserver.SpaceBlogServerApplication`，扫描三个包：`spaceblogserver`、`framework`、`common`
- **分层架构（按业务模块）**：每个模块遵循 `controller → service → mapper` 三层，跨模块调用通过 `api` 接口层
  - `modules/article/` — 文章模块（文章 CRUD、评论、点赞/拉踩、Block 内容编辑器）
  - `modules/auth/` — 认证模块（登录/注册/登出）
  - `modules/user/` — 用户模块（用户信息、角色、权限）
  - `modules/file/` — 文件模块（上传/下载，对接阿里云 OSS）
  - `modules/search/` — 搜索模块（Elasticsearch 全文搜索 + 定时同步）
  - `modules/tag/` — 标签模块（标签管理 + 策略模式关联关系）
- **跨模块通信**：通过 `api/` 接口（如 `ArticleReadApi`），由 `impl/` 实现，避免模块间直接依赖 Service
- **MQ**：`mq/` 子包，RabbitMQ 异步处理文章事件、标签更新
- **定时任务**：`scheduler/` 子包，投票同步、ES 增量同步

### 通用约定
- 分页：使用 PageHelper（`com.github.pagehelper`）
- 统一响应：`AjaxResult`（Success/Error 静态方法）
- MyBatis XML 映射文件：`src/main/resources/mapper/*.xml`
- 实体映射启用驼峰命名转换

## 前端架构要点

### 管端（Manage-RuoYi-Vue3-SpaceBlog）
- 基于若依 Vue3 版本，Element Plus + Vite 6 + Pinia
- JavaScript（非 TypeScript），Vite 插件体系在 `vite/plugins/` 目录
- 布局组件：`src/layout/`，权限控制：`src/permission.js`
- 路由：常量路由 + 动态路由（权限菜单驱动）
- API 代理：`/dev-api` → `http://localhost:8080`

### 用户端（User-Vue3-SpaceBlog）
- Vue3 + TypeScript + Element Plus + Vite 7 + Pinia
- 路由守卫：`src/router/index.ts` — `requiresAuth` 元数据控制登录访问
- 状态管理：`src/stores/`（auth 模块管理 Token 和登录弹窗）
- 核心页面：Home、ArticleDetail、ArticleEditor、Login、Register、Person、Search、TagSearch
- API 代理：`/dev-api` → `http://localhost:8080`（通过环境变量配置）
- 富文本编辑器：Element Tiptap（基于 TipTap）

## 常用命令

### 管端后台（SpaceBlog-Admin）
```bash
cd Backend/SpaceBlog-Project/SpaceBlog-Admin
mvn spring-boot:run          # 启动（也可双击 ry.bat）
mvn clean package             # 打包
```

### 用户端后台（SpaceBlog-User）
```bash
cd Backend/SpaceBlog-Project/SpaceBlog-User/SpaceBlog-Server
mvn spring-boot:run -Dspring.profiles.active=dev    # 以 dev 配置启动
mvn clean package                                    # 打包
```

### 管端前端
```bash
cd Frontend/Manage-RuoYi-Vue3-SpaceBlog
npm install                   # 安装依赖
npm run dev                   # 启动开发服务器（端口 80）
npm run build:prod            # 生产构建
```

### 用户端前端
```bash
cd Frontend/User-Vue3-SpaceBlog
npm install                   # 安装依赖
npm run dev                   # 启动开发服务器
npm run build                 # 构建（含类型检查）
npm run lint                  # ESLint 检查并自动修复
npm run type-check            # 仅 TypeScript 类型检查
```

### 父工程聚合构建
```bash
cd Backend/SpaceBlog-Project
mvn clean install -pl SpaceBlog-Admin    # 仅构建管端
mvn clean install -pl SpaceBlog-User     # 仅构建用户端
```

## 关键技术决策

1. **管端与用户端是两个完全独立的应用**，不共享 Spring 上下文。它们连接同一 MySQL 数据库但使用不同的 Redis db。
2. **用户端跨模块调用**通过 `api/` 接口层抽象，impl 注入 Spring Bean，避免循环依赖。
3. **文章内容使用 Block 结构存储**（`article_block` 表），支持混合内容类型（文本、图片、代码块等），而非单一 HTML/Markdown 字段。
4. **搜索使用 Elasticsearch**，通过定时任务增量同步文章数据（含失败重试机制），同步状态存储在 Redis。
5. **评论点赞/拉踩使用 Redis 暂存增量**，定时批量同步到 MySQL（写回模式），降低数据库写入压力。
6. **标签关联使用策略模式**（`TagRelationStrategy`），支持不同目标类型（文章等）的标签关联/解绑逻辑。
7. 配置中敏感信息（密钥、密码等）通过占位符 + profile-specific 文件管理，`application-dev.yml` 应加入 `.gitignore`。

## 生产环境与文档维护

- 生产服务器通过 `git pull` 从 Gitee 仓库 `https://gitee.com/anonSoyorin/spaceblog.git` 更新。发布前核对服务器分支和提交，明确指定本地 `gitee` 远程，避免误推默认跟踪的 GitHub。
- 项目已部署到生产环境。改动前检查对现有数据、接口和已上线客户端的影响，涉及数据库变更时说明迁移与回滚方式。未经明确授权不操作生产环境。
- 每次新增或修改功能都检查 `SpaceBlog开发接口文档.md`，同步更新受影响的接口、权限、返回值和行为说明。纯界面调整无接口变化时无需改动文档。
