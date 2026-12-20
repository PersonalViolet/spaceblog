<template>
  <div class="home-layout">
    <!-- 左侧主内容区 -->
    <div class="home-main">
    <!-- Tab 切换 -->
    <div class="feed-tabs">
      <button
        :class="['tab-btn', { active: feedType === 'latest' }]"
        @click="switchTab('latest')"
      >
        最新
      </button>
      <button
        :class="['tab-btn', { active: feedType === 'recommended' }]"
        @click="switchTab('recommended')"
      >
        推荐
      </button>
    </div>

    <!-- 文章列表 -->
    <div class="article-list" v-loading="loading && articles.length === 0">
      <template v-if="articles.length > 0">
        <article
          v-for="item in articles"
          :key="item.id"
          class="article-card"
          @click="goToArticle(item, $event)"
        >
          <!-- 封面图 -->
          <div class="card-cover" v-if="item.coverAssetUrl">
            <img :src="item.coverAssetUrl" :alt="item.title" />
          </div>

          <!-- 正文区 -->
          <div class="card-body">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-summary" v-if="item.summary">{{ item.summary }}</p>

            <!-- 元信息 -->
            <div class="card-meta">
              <div class="author-info">
                <img
                  v-if="item.authorAvatarUrl"
                  :src="item.authorAvatarUrl"
                  class="author-avatar"
                />
                <span v-else class="author-avatar-placeholder">👤</span>
                <span class="author-name">{{ item.username || '匿名用户' }}</span>
              </div>

              <div class="article-stats">
                <span class="stat-item" v-if="item.publishedAt">
                  {{ formatTime(item.publishedAt) }}
                </span>
                <span class="stat-item">👁 {{ formatCount(item.views) }}</span>
                <span class="stat-item">👍 {{ formatCount(item.likes) }}</span>
                <span class="stat-item">⭐ {{ formatCount(item.stars) }}</span>
              </div>
            </div>
          </div>
        </article>
      </template>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <p>暂无文章</p>
      </div>
    </div>

    <!-- 加载更多提示 -->
    <div class="load-more" v-if="articles.length > 0">
      <span v-if="loading">加载中...</span>
      <span v-else-if="noMore">— 没有更多了 —</span>
    </div>
    </div>

    <!-- 右侧边栏 -->
    <aside class="home-sidebar">
      <Advertisement location="home_sidebar" />
    </aside>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, onUnmounted } from 'vue'
import {
  getArticleFeed,
  type ArticleFeedVO,
  type ArticleFeedQueryDTO,
  type ArticleCursorPageVO,
} from '@/api/article/userArticleApi'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import Advertisement from '@/components/Advertisement.vue'

const { navigate } = useSmartNavigate()

// ==================== 状态 ====================

const feedType = ref<'latest' | 'recommended'>('latest')
const articles = ref<ArticleFeedVO[]>([])
const loading = ref(false)
const noMore = ref(false)

// 游标
const lastPublishedAt = ref<number | null>(null)
const lastScore = ref<number | null>(null)
const lastId = ref<number | null>(null)

// ==================== 方法 ====================

/** 切换 Tab */
function switchTab(type: 'latest' | 'recommended') {
  if (feedType.value === type) return
  feedType.value = type
  // 重置
  articles.value = []
  lastPublishedAt.value = null
  lastScore.value = null
  lastId.value = null
  noMore.value = false
  loadFeed()
}

/** 加载 Feed */
async function loadFeed() {
  if (loading.value || noMore.value) return
  loading.value = true

  try {
    const params: ArticleFeedQueryDTO = {
      feedType: feedType.value,
      limit: 10,
    }
    if (feedType.value === 'latest') {
      params.lastPublishedAt = lastPublishedAt.value
      params.lastId = lastId.value
    } else {
      params.lastScore = lastScore.value
      params.lastId = lastId.value
    }

    const result: ArticleCursorPageVO<ArticleFeedVO> = await getArticleFeed(params)

    if (result.records && result.records.length > 0) {
      articles.value.push(...result.records)
    }

    // 更新游标
    if (feedType.value === 'latest') {
      lastPublishedAt.value = result.lastPublishedAt ?? null
    }
    lastScore.value = result.lastScore ?? null
    lastId.value = result.lastId ?? null

    // 无游标 → 没有更多了
    if (result.lastId == null) {
      noMore.value = true
    }
  } catch (e) {
    console.error('加载 Feed 失败:', e)
  } finally {
    loading.value = false
  }
}

/** 跳转到文章详情（Ctrl/Cmd + 单击 或 鼠标中键 → 新标签页打开） */
function goToArticle(article: ArticleFeedVO, event?: MouseEvent) {
  const userId = article.userCreateBy
  if (userId && article.id) {
    navigate(`/article/${userId}/${article.id}`, event)
  }
}

/** 格式化时间（显示相对时间） */
function formatTime(timeStr: string): string {
  const now = Date.now()
  const then = new Date(timeStr).getTime()
  const diff = now - then
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  if (hours < 24) return `${hours} 小时前`
  if (days < 30) return `${days} 天前`
  return new Date(timeStr).toLocaleDateString('zh-CN')
}

/** 格式化计数 */
function formatCount(num: number | undefined): string {
  if (num == null) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return String(num)
}

// ==================== 无限滚动 ====================

function onScroll() {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const windowHeight = window.innerHeight
  const docHeight = document.documentElement.scrollHeight

  // 距离底部 200px 时触发加载
  if (docHeight - scrollTop - windowHeight < 200) {
    loadFeed()
  }
}

onMounted(() => {
  loadFeed()
  window.addEventListener('scroll', onScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<style scoped>
/* ==================== 整体布局 ==================== */

.home-layout {
  display: flex;
  gap: 32px;
  max-width: 1080px;
  margin: 0 auto;
  padding: 20px 16px;
}

.home-main {
  flex: 1;
  min-width: 0;
}

.home-sidebar {
  flex-shrink: 0;
  width: 300px;
}

/* ==================== Tab ==================== */

.feed-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  border-bottom: 1px solid var(--el-border-color-light);
  padding-bottom: 12px;
}

.tab-btn {
  padding: 8px 20px;
  border: none;
  background: none;
  font-size: 16px;
  color: var(--el-text-color-regular);
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: var(--el-text-color-primary);
  background: var(--el-fill-color-light);
}

.tab-btn.active {
  color: #409eff;
  background: var(--el-color-primary-light-9);
  font-weight: 600;
}

/* ==================== 文章卡片 ==================== */

.article-list {
  min-height: 200px;
}

.article-card {
  display: flex;
  gap: 16px;
  padding: 20px 0;
  border-bottom: 1px solid var(--el-border-color-light);
  cursor: pointer;
  transition: background 0.15s;
}

.article-card:hover {
  background: var(--el-fill-color-light);
  margin: 0 -12px;
  padding-left: 12px;
  padding-right: 12px;
  border-radius: 8px;
}

.card-cover {
  flex-shrink: 0;
  width: 140px;
  height: 94px;
  border-radius: 8px;
  overflow: hidden;
  background: var(--el-fill-color-light);
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0 0 6px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin: 0 0 10px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ==================== 元信息 ==================== */

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.author-avatar-placeholder {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--el-fill-color);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.author-name {
  font-size: 13px;
  color: var(--el-text-color-regular);
}

.article-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.stat-item {
  white-space: nowrap;
}

/* ==================== 空状态 & 加载 ==================== */

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: var(--el-text-color-secondary);
  font-size: 15px;
}

.load-more {
  text-align: center;
  padding: 24px 0;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

/* ==================== 响应式 ==================== */

@media (max-width: 860px) {
  .home-layout {
    flex-direction: column;
    gap: 24px;
  }

  .home-sidebar {
    width: 100%;
  }
}

@media (max-width: 600px) {
  .home-layout {
    padding: 12px;
  }

  .article-card {
    gap: 12px;
  }

  .card-cover {
    width: 100px;
    height: 68px;
  }

  .card-title {
    font-size: 16px;
  }

  .article-stats {
    gap: 8px;
    font-size: 11px;
  }
}
</style>
