#!/bin/sh
# ============================================================
# certbot 自动签发 + 自动续期（Let's Encrypt / webroot 模式）
#
#   · 首次：申请证书（前置条件：域名已解析到本机 + 80 端口可外网访问）
#   · 之后：每 12h 检查一次，到期前自动续期（证书有效期 90 天）
#   · 证书写入共享卷 /etc/letsencrypt（nginx 只读同一卷并加载）
#
# 环境变量：
#   DOMAIN          域名（必填）
#   CERTBOT_EMAIL   Let's Encrypt 注册邮箱（用于到期提醒，建议填写）
#   CERTBOT_STAGING  true = 使用测试 CA，验证签发流程、避免正式证书速率限制
# ============================================================

set -e

# 优雅退出：docker stop 时结束循环
trap 'echo "[certbot] 收到退出信号，退出"; exit 0' TERM INT

DOMAIN="${DOMAIN:?错误: 未设置环境变量 DOMAIN}"
EMAIL="${CERTBOT_EMAIL:-}"
STAGING="${CERTBOT_STAGING:-false}"

STAGING_ARGS=""
[ "${STAGING}" = "true" ] && STAGING_ARGS="--staging"

# 未配置邮箱时退化为匿名注册（Let's Encrypt 允许）
EMAIL_ARGS="--register-unsafely-without-email"
if [ -n "${EMAIL}" ]; then
    EMAIL_ARGS="--email ${EMAIL}"
fi

echo "[certbot] 域名=${DOMAIN} 邮箱=${EMAIL:-未配置} staging=${STAGING}"

while :; do
    echo "[certbot] 检查证书状态..."
    # --keep-until-expiring：证书有效且未到期则跳过（避免对 CA 重复请求）
    # 注意：EMAIL_ARGS / STAGING_ARGS 故意不加引号，作为多参数展开
    certbot certonly --webroot -w /var/www/certbot \
        -d "${DOMAIN}" \
        ${EMAIL_ARGS} \
        --agree-tos \
        --no-eff-email \
        --keep-until-expiring \
        --non-interactive \
        ${STAGING_ARGS} \
        || echo "[certbot] 签发/续期失败（检查域名解析、80 端口、速率限制），12h 后重试"

    echo "[certbot] 本轮完成，12h 后再次检查"
    sleep 12h
done
