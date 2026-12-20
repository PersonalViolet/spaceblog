<script setup lang="ts">
import { computed } from 'vue'

/**
 * 网站备案信息 Footer
 *
 * 备案号通过构建时环境变量注入（docker 部署链路）：
 *   docker/.env → docker-compose nginx build args → nginx/Dockerfile ENV → import.meta.env
 * 未配置备案号时（如本地开发），自动隐藏整个 Footer。
 */
const icpBeian = import.meta.env.VITE_ICP_BEIAN as string | undefined
const gonganBeian = import.meta.env.VITE_GONGAN_BEIAN as string | undefined

// 任一备案号已配置才展示 footer
const showFooter = computed(() => Boolean(icpBeian || gonganBeian))

// 公安备案号链接：从"粤公网安备4409..."中提取数字段，拼接全国公安网查询地址
const gonganLink = computed(() => {
  if (!gonganBeian) return ''
  const code = gonganBeian.match(/\d+/)?.[0] ?? ''
  return code ? `https://beian.mps.gov.cn/#/query/webSearch?code=${code}` : ''
})

const icpLink = 'https://beian.miit.gov.cn/'
</script>

<template>
  <el-footer v-if="showFooter" class="site-footer">
    <div class="footer-content">
      <!-- ICP 备案 -->
      <a
        v-if="icpBeian"
        class="footer-link"
        :href="icpLink"
        target="_blank"
        rel="noopener noreferrer"
      >
        {{ icpBeian }}
      </a>

      <!-- 公安备案 -->
      <a
        v-if="gonganBeian"
        class="footer-link"
        :href="gonganLink"
        target="_blank"
        rel="noopener noreferrer"
      >
        <img src="/beian.png" class="gongan-icon" alt="公安备案" />
        {{ gonganBeian }}
      </a>
    </div>
  </el-footer>
</template>

<style scoped lang="scss">
.site-footer {
  height: auto;
  padding: 14px 0 20px;
  border-top: 1px solid var(--el-border-color-lighter);
  background: var(--el-bg-color);
  text-align: center;

  .footer-content {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 20px;
    flex-wrap: wrap;
    font-size: 13px;
    color: var(--el-text-color-secondary);

    .footer-link {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      color: var(--el-text-color-secondary);
      text-decoration: none;
      transition: color 0.2s;

      &:hover {
        color: var(--el-color-primary);
      }
    }

    .gongan-icon {
      width: 16px;
      height: 16px;
      vertical-align: text-bottom;
    }
  }
}
</style>
