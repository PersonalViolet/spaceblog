# ============================================================
# Nginx 镜像：多阶段构建两个前端 + 托管静态文件 + 反向代理
# 构建参数：
#   VITE_USER_BASE_API   用户端前端后端地址（默认 /user-api，走 nginx 反代）
#   VITE_ADMIN_BASE_API  管端前端后端地址（默认 /prod-api，走 nginx 反代）
# 说明：docker-compose 中还会将宿主 Frontend/*/dist 以 volume 挂载，
#       volume 优先级高于本镜像内文件，可实现免重建替换静态资源。
# ============================================================

# ---- 用户端前端构建 ----
# 每一个 FROM 都相当于一台全新的电脑
FROM node:20-alpine AS user-build
# 创建并切换到 /app 目录
WORKDIR /app
COPY Frontend/User-Vue3-SpaceBlog/package*.json ./
RUN npm install --registry=https://registry.npmmirror.com
COPY Frontend/User-Vue3-SpaceBlog/ ./
# 定义在构建过程中传递给构建器的变量 VITE_USER_BASE_API，默认值为 /user-api
ARG VITE_USER_BASE_API=/user-api
# 网站备案号（未配置时前端 Footer 自动隐藏）：
#   VITE_ICP_BEIAN     ICP 备案号，如 粤ICP备2026080692号
#   VITE_GONGAN_BEIAN  公安备案号，如 粤公网安备44098202441184号
ARG VITE_ICP_BEIAN=""
ARG VITE_GONGAN_BEIAN=""
# 在容器内部设置环境变量
ENV VITE_APP_BASE_API=${VITE_USER_BASE_API} \
    VITE_ICP_BEIAN=${VITE_ICP_BEIAN} \
    VITE_GONGAN_BEIAN=${VITE_GONGAN_BEIAN}
RUN npm run build

# ---- 管端前端构建 ----
# 每一个 FROM 都相当于一台全新的电脑
FROM node:20-alpine AS admin-build
WORKDIR /app
COPY Frontend/Manage-RuoYi-Vue3-SpaceBlog/package*.json ./
RUN npm install --registry=https://registry.npmmirror.com
COPY Frontend/Manage-RuoYi-Vue3-SpaceBlog/ ./
ARG VITE_ADMIN_BASE_API=/admin-api
ENV VITE_APP_ENV=production \
    VITE_APP_BASE_API=${VITE_ADMIN_BASE_API}
RUN npm run build:prod

# ---- 运行阶段 ----
FROM nginx:1.27-alpine
COPY --from=user-build /app/dist/ /usr/share/nginx/html/user/
COPY --from=admin-build /app/dist/ /usr/share/nginx/html/admin/
EXPOSE 80
