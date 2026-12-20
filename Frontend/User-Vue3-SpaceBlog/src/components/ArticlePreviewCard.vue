<template>
  <article class="apc-card" @click="handleClick">
    <div class="apc-body">
      <div class="apc-text">
        <el-tag v-if="article.hiddenByAdmin" size="small" type="warning">管理员已隐藏 · 仅自己可见</el-tag>
        <h3 class="apc-title" v-html="displayTitle"></h3>
        <p class="apc-summary" v-html="displaySummary"></p>

        <div class="apc-meta">
          <span class="apc-meta-item">
            <el-icon><User /></el-icon>
            {{ authorLabel }}
          </span>
          <span class="apc-meta-dot">·</span>
          <span class="apc-meta-item">发布于 {{ publishTime }}</span>
        </div>

        <div class="apc-stats">
          <span class="apc-stat">
            <el-icon><View /></el-icon>
            {{ viewsCount }}
          </span>
          <span class="apc-stat">
            <el-icon><Star /></el-icon>
            {{ starsCount }}
          </span>
          <span class="apc-stat">
            <LikeIcon class="apc-like-icon" />
            {{ likesCount }}
          </span>
        </div>
      </div>

      <div class="apc-cover" :class="{ placeholder: !hasCover }">
        <img
          v-if="hasCover"
          :src="coverUrl"
          :alt="articleTitle"
          class="apc-cover-img"
          @error="onCoverError"
        />
        <div v-else class="apc-cover-empty">
          <el-icon><Picture /></el-icon>
          <span>{{ coverPlaceholder }}</span>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { Picture, Star, User, View } from '@element-plus/icons-vue'
import LikeIcon from '@/components/LikeIcon.vue'
import { formatDate } from '@/utils/format-date'

/** 通用的文章预览数据接口，兼容搜索、标签筛选、个人文章列表等多种数据源 */
export interface ArticlePreviewItem {
  id: number | string
  hiddenByAdmin?: boolean
  title?: string | null
  summary?: string | null
  coverAssetUrl?: string | null
  cover_asset_url?: string | null

  /** 作者名（搜索接口返回） */
  author?: string | null
  /** 作者 ID（搜索接口返回） */
  authorId?: number | string | null
  /** 作者 ID（用户端接口返回） */
  userCreateBy?: number | string | null
  user_create_by?: number | string | null
  /** 用户名 */
  username?: string | null

  /** 高亮标题（搜索接口返回） */
  highlightTitle?: string | null
  /** 高亮摘要（搜索接口返回） */
  highlightSummary?: string | null

  views?: number | string | null
  stars?: number | string | null
  likes?: number | string | null

  publishedAt?: string | null
  published_at?: string | null
  createTime?: string | null
  create_time?: string | null
}

const props = defineProps<{
  article: ArticlePreviewItem
}>()

const emit = defineEmits<{
  click: [article: ArticlePreviewItem, event: MouseEvent]
}>()

const coverLoadFailed = ref(false)

// ---- 工具 ----

function toNum(v: number | string | null | undefined): number {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

function pickStr(...values: (string | null | undefined)[]): string {
  for (const v of values) {
    if (v != null && String(v).trim()) return String(v).trim()
  }
  return ''
}

// ---- 计算属性 ----

const articleTitle = computed(() => props.article.title?.trim() || '未命名文章')

const displayTitle = computed(() => {
  const hl = pickStr(props.article.highlightTitle)
  return hl || articleTitle.value
})

const displaySummary = computed(() => {
  const hl = pickStr(props.article.highlightSummary)
  return hl || props.article.summary?.trim() || '暂无摘要'
})

const coverUrl = computed(() =>
  pickStr(props.article.coverAssetUrl, props.article.cover_asset_url),
)

const hasCover = computed(() => !!coverUrl.value && !coverLoadFailed.value)

const coverPlaceholder = computed(() =>
  coverLoadFailed.value ? '封面加载失败' : '暂无封面',
)

const authorId = computed(() => {
  const raw =
    props.article.authorId ??
    props.article.userCreateBy ??
    props.article.user_create_by
  return toNum(raw)
})

const authorLabel = computed(() => {
  const name = pickStr(
    props.article.author,
    props.article.username,
  )
  if (name) return name
  if (authorId.value > 0) return `用户 ${authorId.value}`
  return '未知作者'
})

const publishTime = computed(() => {
  const raw = pickStr(
    props.article.publishedAt,
    props.article.published_at,
    props.article.createTime,
    props.article.create_time,
  )
  return formatDate(raw || undefined)
})

const viewsCount = computed(() => toNum(props.article.views))
const starsCount = computed(() => toNum(props.article.stars))
const likesCount = computed(() => toNum(props.article.likes))

// ---- 封面错误 ----

watch(coverUrl, () => {
  coverLoadFailed.value = false
})

function onCoverError() {
  coverLoadFailed.value = true
}

// ---- 点击 ----

function handleClick(event: MouseEvent) {
  emit('click', props.article, event)
}
</script>

<style scoped>
.apc-card {
  margin-bottom: 14px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 20px;
  background: var(--el-bg-color);
  transition: all 0.24s ease;
  cursor: pointer;
}

.apc-card:hover {
  border-color: var(--el-color-primary-light-7);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.14);
}

.apc-body {
  display: flex;
  gap: 18px;
}

.apc-text {
  flex: 1;
  min-width: 0;
}

.apc-title {
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 19px;
  font-weight: 700;
  line-height: 1.45;
}

.apc-summary {
  margin: 10px 0;
  color: var(--el-text-color-regular);
  line-height: 1.7;
  font-size: 14px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
}

.apc-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.apc-meta-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.apc-meta-dot {
  color: var(--el-text-color-secondary);
}

.apc-stats {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 18px;
  color: var(--el-text-color-regular);
  font-size: 13px;
}

.apc-stat {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.apc-like-icon {
  width: 16px;
  height: 16px;
}

.apc-cover {
  width: 150px;
  aspect-ratio: 4 / 3;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--el-color-primary-light-9), var(--el-color-primary-light-8));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.apc-cover.placeholder {
  border: 1px dashed var(--el-color-primary-light-7);
}

.apc-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.apc-cover-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--el-text-color-regular);
  font-size: 12px;
  gap: 6px;
  text-align: center;
  padding: 8px;
}

.apc-cover-empty .el-icon {
  font-size: 24px;
}

/* 搜索高亮 */
:deep(em) {
  color: var(--el-color-warning);
  background: var(--el-color-warning-light-9);
  font-style: normal;
  border-radius: 3px;
  padding: 0 2px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .apc-body {
    flex-direction: column;
    gap: 12px;
  }

  .apc-cover {
    width: 100%;
    aspect-ratio: 16 / 9;
    max-height: 220px;
  }

  .apc-title {
    font-size: 17px;
  }
}
</style>
