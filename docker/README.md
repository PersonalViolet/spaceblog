# SpaceBlog Docker 部署指南

使用 Docker Compose 一键部署全栈项目到 Linux 服务器。

## 一、环境准备

| 组件 | 版本要求 |
|---|---|
| Linux 服务器 | 轻量应用服务器（2C4G 起步，MySQL+后端+前端约占用 2~3G 内存） |
| Docker | ≥ 20.10（含 compose v2） |
| 域名 | **必须有**（Let's Encrypt 要求；无域名时可用 IP + HTTP 先跑通） |

检查命令：
```bash
docker --version && docker compose version
```

## 二、目录说明

```
docker/
├── .env.example          # 环境变量模板（复制为 .env 使用）
├── docker-compose.yml    # 服务编排（7 个服务）
├── nginx.conf            # Nginx 反代 + 静态托管
├── README.md
├── certbot/              # 将来 HTTPS 证书目录（自动创建）
├── spaceblog-user-backend/Dockerfile
├── spaceblog-admin-backend/Dockerfile
├── spaceblog-user-frontend/Dockerfile
└── spaceblog-admin-frontend/Dockerfile
```

## 三、快速启动

### 1. 将项目上传到服务器

任选：git clone / scp / 压缩包上传。**注意不要上传 `node_modules`、`target`、`.git`**（Docker 会重新构建）。

### 2. 创建并填写环境变量

```bash
cd docker
cp .env.example .env
vim .env   # 填入真实值
```

必填项（尤其密钥）：
- `MYSQL_ROOT_PASSWORD` / `MYSQL_PASSWORD`：数据库密码
- `REDIS_PASSWORD`：Redis 密码
- `MEILI_MASTER_KEY`：MeiliSearch 主密钥
- `SPACEBLOG_SECRET_KEY`：JWT 签名密钥，**必须 ≥ 32 字节**，生成：
  ```bash
  openssl rand -base64 48
  ```
- `OSS_*` / `ADMIN_OSS_*`：阿里云 OSS 凭证
- `DOMAIN`：你的域名

### 3. 确认数据库脚本

`docker-compose.yml` 会自动把 `../DataBase/SQL/*.sql` 挂载为 MySQL 首次初始化脚本。首次启动时 MySQL 会自动按文件名顺序执行建表。

⚠️ **如果 `DataBase/SQL` 目录中有多个版本的建表 SQL，请确认它们不冲突**（若依 管端表和用户端表都在同一库 `space-blog`）。

### 4. 构建并启动

```bash
docker compose up -d --build
```

查看状态：
```bash
docker compose ps
docker compose logs -f
```

首次构建较慢（Maven 下载依赖 + npm install），约 5~15 分钟。

### 5. 验证

| 地址 | 说明 |
|---|---|
| `http://服务器IP/` | 用户端前端 |
| `http://服务器IP/admin/` | 管端前端 |
| `http://localhost:8081/...`（服务器内）| 用户端后端健康检查 |
| `http://localhost:8080/...`（服务器内）| 管端后端健康检查 |

## 四、配置要点（如何连接各组件）

后端容器通过**环境变量**注入连接信息，而不是 jar 里的 application.yml。

| 组件 | 容器内地址 | 备注 |
|---|---|---|
| MySQL | `mysql:3306` | 只在 compose 内网，不暴露宿主端口 |
| Redis | `redis:6379` | 同上 |
| MeiliSearch | `meilisearch:7700` | 同上 |
| 用户端后端 | `user-backend:8081` | 只绑定宿主 127.0.0.1 |
| 管端后端 | `admin-backend:8080` | 只绑定宿主 127.0.0.1 |

前端通过 Nginx 同源反代访问后端：
- 用户端前端 API 基址 = `/user-api` → 反代 `user-backend:8081`
- 管端前端 API 基址 = `/admin-api` → 反代 `admin-backend:8080`

> 前端构建参数在 Dockerfile 中已通过 `ARG VITE_APP_BASE_API` 默认设好（/user-api、/prod-api），无需手动传。若你想让前端直接请求某个完整域名，改 `docker-compose.yml` 的 `build.args` 或在 `.env` 加 `VITE_USER_BASE_API` / `VITE_ADMIN_BASE_API`（compose 未自动透传，需在 nginx 服务 `build.args` 手动加）。

## 五、数据与日志

```bash
# 数据卷（删除前务必备份）
docker volume ls | grep spaceblog
docker exec -it spaceblog-mysql mysql -uroot -p$MYSQL_ROOT_PASSWORD space-blog

# 日志
tail -f /home/spaceblog/logs/user/sys-error.log    # 用户端后端错误
tail -f /home/spaceblog/logs/admin/sys-error.log   # 管端后端错误
tail -f /home/spaceblog/logs/nginx/error.log       # Nginx
```

## 六、开启 HTTPS（Let's Encrypt）

**前提**：`DOMAIN` 已解析到本服务器，且 80 端口可公网访问。

**推荐方式：certbot --nginx（自动改写配置 + 自动续期）**

```bash
# 1. 进入 nginx 容器内部安装 certbot 太复杂，更简单的方式是用官方 certbot 容器：
docker run --rm -it \
  -v $(pwd)/certbot/conf:/etc/letsencrypt \
  -v $(pwd)/certbot/www:/var/www/certbot \
  -p 80:80 \
  certbot/certbot certonly --webroot \
  -w /var/www/certbot \
  -d your-domain.com
```

签发成功后证书在 `docker/certbot/conf/live/your-domain.com/`。然后在 `nginx.conf` 增加 443 server 块：

```nginx
server {
    listen 443 ssl;
    server_name your-domain.com;
    ssl_certificate     /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    # ... 与 80 相同 location 配置 ...
}
server {
    listen 80;
    server_name your-domain.com;
    # 强制跳转 HTTPS
    return 301 https://$host$request_uri;
}
```

自动续期（crontab 每周执行一次）：
```bash
0 3 * * 0 docker run --rm -v $(pwd)/certbot/conf:/etc/letsencrypt -v $(pwd)/certbot/www:/var/www/certbot certbot/certbot renew
```

> **为什么方便**：因为 Nginx 容器把 `certbot/conf` 目录挂载到了宿主，证书既不被容器绑定、又能被 Nginx 读到；续期只需 cron 跑 certbot 容器 + `docker exec spaceblog-nginx nginx -s reload`。HTTPS 改造不动容器，只改 nginx.conf 加一段 443 server 块。

**不推荐但可行**：用 certbot 的 `--nginx` 插件模式，需要把 certbot 装进 Nginx 容器，维护成本高。

## 七、常见问题

**Q1: 后端容器启动失败，日志显示连不上 MySQL**
- 确认 MySQL 健康检查通过：`docker compose ps` 看 mysql 是否 `healthy`
- 确认 `.env` 的 `MYSQL_*` 与 `DB_*`/`ADMIN_DB_*` 密码一致
- 首次初始化 SQL 失败会卡在 mysql 容器，用 `docker compose logs mysql` 查看

**Q2: JWT 报"长度不足 32 字节"**
- `SPACEBLOG_SECRET_KEY` 太短，用 `openssl rand -base64 48` 重新生成

**Q3: 前端能打开但接口 404**
- 确认前端 API 基址与 nginx location 匹配（`/user-api`、`/prod-api`）
- `docker compose logs nginx` 看是否反代成功

**Q4: 上传文件失败**
- 确认 `.env` 中 `OSS_*` 填对，且 OSS 有对应 bucket 与权限
- Nginx `client_max_body_size` 已设 100m

**Q5: 想改某个后端端口**
- 改 `.env` 的端口映射，或 `docker-compose.yml` 中 `ports`，同时确认后端 jar 内 `server.port` 对应

## 八、更新部署

```bash
git pull                      # 拉最新代码
cd docker
docker compose up -d --build  # 重建有变更的服务
```

数据库结构变更需手动执行新的 SQL（或删掉 MySQL 数据卷重初始化，但**会清空数据**，慎用）。
