#!/bin/sh
# ============================================================
# Nginx 入口脚本：根据证书是否就绪自动切换 HTTP / HTTPS 配置
#
#   · 无证书：渲染 nginx-http.conf（仅 80，含 ACME 校验目录），
#     站点照常以 HTTP 运行，同时供 certbot 完成域名校验
#   · 有证书：渲染 nginx-https.conf（80 跳 443 + 443 SSL）
#   · 证书出现后自动 reload 切到 HTTPS；之后每 6h reload 一次，
#     加载 certbot 续期后的新证书
#
# 模板中的 __DOMAIN__ 会被替换为实际域名（环境变量 DOMAIN）。
# ============================================================

set -e

# 优雅退出：收到 SIGTERM/SIGINT 时先让 nginx 平滑关闭
trap 'echo "[nginx-entrypoint] 收到退出信号，关闭 nginx"; nginx -s quit 2>/dev/null || true; exit 0' TERM INT

DOMAIN="${DOMAIN:-example.com}"
TEMPLATE_HTTP="/etc/nginx/nginx-http.conf"
TEMPLATE_HTTPS="/etc/nginx/nginx-https.conf"
CERT_DIR="/etc/letsencrypt/live/${DOMAIN}"

echo "[nginx-entrypoint] 域名: ${DOMAIN}"

have_cert() {
    [ -f "${CERT_DIR}/fullchain.pem" ] && [ -f "${CERT_DIR}/privkey.pem" ]
}

# 渲染指定模式配置到 /etc/nginx/nginx.conf（$1 = http|https）
render() {
    if [ "$1" = "https" ]; then
        sed "s|__DOMAIN__|${DOMAIN}|g" "${TEMPLATE_HTTPS}" > /etc/nginx/nginx.conf
    else
        sed "s|__DOMAIN__|${DOMAIN}|g" "${TEMPLATE_HTTP}" > /etc/nginx/nginx.conf
    fi
}

# ---- 初始启动：根据当前证书状态决定模式 ----
CURRENT=""
if have_cert; then
    echo "[nginx-entrypoint] 检测到证书，以 HTTPS 模式启动"
    CURRENT="https"
    render https
else
    echo "[nginx-entrypoint] 未检测到证书，以 HTTP 模式启动（等待 certbot 签发）"
    CURRENT="http"
    render http
fi

# 前台守护 nginx（日志直接进容器 stdout/stderr）
nginx -g "daemon off;" &
NGINX_PID=$!
echo "[nginx-entrypoint] nginx 已启动 (pid=${NGINX_PID})"

# ---- 监视循环：证书状态变化时切换配置 ----
while :; do
    if have_cert; then
        if [ "${CURRENT}" != "https" ]; then
            echo "[nginx-entrypoint] 证书已就绪，切换到 HTTPS"
            CURRENT="https"
            render https
            nginx -s reload
        fi
        # 证书就绪后每 6h reload 一次，加载续期后的新证书
        sleep 6h
        nginx -s reload
    else
        if [ "${CURRENT}" != "http" ]; then
            echo "[nginx-entrypoint] 证书不可用，回退到 HTTP"
            CURRENT="http"
            render http
            nginx -s reload
        fi
        # 无证书时每 60s 检查一次，尽快在签发后切到 HTTPS
        sleep 60
    fi
done
