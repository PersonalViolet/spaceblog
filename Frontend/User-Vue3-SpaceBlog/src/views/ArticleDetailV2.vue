<template>
  <div class="article-detail-v2-page">
    <div class="page-content">
      <!-- 左侧作者卡片 -->
      <div class="author-sidebar">
        <el-card class="author-card" v-if="authorInfo" shadow="hover">
          <div class="author-header">
            <el-avatar
              :size="64"
              :src="authorInfo.avatarUrl || defaultAvatar"
              class="author-avatar"
              @click="goToAuthorProfile"
            />
            <h3 class="author-name">{{ authorInfo.username }}</h3>
            <p class="author-intro">{{ authorInfo.intro || '这个人很懒，什么都没写~' }}</p>
          </div>
          <div class="author-stats">
            <div class="stat-item">
              <span class="count">{{ authorInfo.articleCount || 0 }}</span>
              <span class="label">文章</span>
            </div>
            <div class="stat-item">
              <span class="count">{{ authorInfo.starCount || 0 }}</span>
              <span class="label">获赞</span>
            </div>
            <div class="stat-item">
              <span class="count">{{ authorInfo.likeCount || 0 }}</span>
              <span class="label">粉丝</span>
            </div>
          </div>
        </el-card>

        <el-card v-else class="author-card" shadow="never">
          <el-skeleton animated>
            <template #template>
              <div style="display: flex; flex-direction: column; align-items: center;">
                <el-skeleton-item variant="circle" style="width: 64px; height: 64px; margin-bottom: 12px;" />
                <el-skeleton-item variant="text" style="width: 50%; margin-bottom: 8px;" />
                <el-skeleton-item variant="text" style="width: 80%;" />
              </div>
            </template>
          </el-skeleton>
        </el-card>
      </div>

      <!-- 中间文章内容 -->
      <div class="article-main">
        <!-- 骨架屏 -->
        <template v-if="loading">
          <el-skeleton :rows="8" animated />
        </template>

        <!-- 文章内容 -->
        <template v-else-if="article">
          <article class="article-content-wrapper">
            <!-- 标题区 -->
            <h1 class="article-title">{{ article.title }}</h1>

            <!-- 标签 -->
            <div class="article-tags" v-if="tagVOs.length > 0">
              <el-tag
                v-for="tag in tagVOs"
                :key="tag.id"
                size="small"
                class="article-tag"
                @click="goToTag(tag.slug)"
              >
                #{{ tag.displayName }}
              </el-tag>
            </div>

            <!-- Meta 信息 -->
            <div class="article-meta">
              <span>发布于 {{ formatTime((article.publishedAt || article.createTime) ?? '') }}</span>
              <span v-if="article.publishedAt !== article.updateTime">
                · 更新于 {{ formatTime(article.updateTime ?? '') }}
              </span>
              <span>· {{ article.views }} 阅读</span>
              <span>· {{ article.likes }} 赞</span>
            </div>

            <!-- 作者操作 -->
            <div class="owner-actions" v-if="isOwner">
              <el-button text type="primary" @click="goToEdit">编辑</el-button>
              <el-dropdown @command="handleStatusChange">
                <el-button text type="info">
                  {{ statusLabel }}
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="0">草稿</el-dropdown-item>
                    <el-dropdown-item command="1">发布</el-dropdown-item>
                    <el-dropdown-item command="2">归档</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>

            <!-- 封面图 -->
            <div v-if="article.coverAssetUrl" class="article-cover">
              <img :src="article.coverAssetUrl" :alt="article.title" />
            </div>

            <!-- Markdown 渲染内容 -->
            <div
              class="article-body markdown-body"
              v-html="renderedMarkdown"
              ref="articleBodyRef"
            />

            <!-- 点赞 -->
            <div class="article-like-bar">
              <el-button
                :type="liked ? 'primary' : 'default'"
                size="large"
                round
                @click="toggleLike"
              >
                <el-icon><Star /></el-icon>
                赞 {{ displayLikes }}
              </el-button>
            </div>
          </article>

          <!-- 评论区（复用现有组件） -->
          <div id="comments" class="comments-section">
            <Comment :article-id="article.id" />
          </div>
        </template>

        <!-- 文章不存在 -->
        <el-empty v-else description="文章不存在或已被删除" />
      </div>

      <!-- 右侧目录 -->
      <div class="toc-sidebar" v-if="tocList.length > 0">
        <nav class="toc-nav">
          <h4 class="toc-title">目录</h4>
          <ul class="toc-list">
            <li
              v-for="(item, index) in tocList"
              :key="index"
              :class="['toc-item', `toc-level-${item.level}`, { active: activeTocIndex === index }]"
              @click="scrollToHeading(item.id)"
            >
              {{ item.text }}
            </li>
          </ul>
        </nav>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Star, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

import { getMarkdownArticleDetail } from '@/api/article/articleEditorV2Api'
import { updateArticleStatus } from '@/api/article/userArticleApi'
import { getUserProfile } from '@/api/user/UserProfileApi'
import { incrementArticleViews } from '@/api/article/userArticleApi'
import { useUserStore } from '@/stores/user'
import Comment from '@/components/Comment.vue'
import type { ArticleMarkdownDetailVO, TagVO, Article } from '@/api/article/articleEditorV2Api'
import type { UserProfileVO } from '@/api/user/UserProfileApi'
import defaultAvatar from '@/assets/icons/defaultAvatar.svg'

// ==================== 路由 ====================
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// ==================== Markdown 渲染 ====================
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight(str: string, lang: string) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(str, { language: lang }).value
      } catch { /* fallback */ }
    }
    return ''
  },
})

// ==================== 状态 ====================
const loading = ref(true)
const article = ref<Article | null>(null)
const contentMd = ref('')
const isOwner = ref(false)
const tagVOs = ref<TagVO[]>([])
const authorInfo = ref<UserProfileVO | null>(null)
const liked = ref(false)
const articleBodyRef = ref<HTMLElement | null>(null)

// ==================== 计算属性 ====================
const renderedMarkdown = computed(() => {
  if (!contentMd.value) return ''
  return md.render(contentMd.value)
})

const displayLikes = computed(() => {
  const base = article.value?.likes || 0
  return liked.value ? base + 1 : base
})

const statusLabel = computed(() => {
  const map: Record<number, string> = { 0: '草稿', 1: '已发布', 2: '已归档' }
  return map[article.value?.status ?? 0] || '未知'
})

// ==================== 目录生成 ====================
interface TocItem {
  id: string
  text: string
  level: number
}
const tocList = ref<TocItem[]>([])
const activeTocIndex = ref(0)

function generateToc() {
  if (!articleBodyRef.value) return
  const headings = articleBodyRef.value.querySelectorAll('h1, h2, h3, h4')
  tocList.value = Array.from(headings).map((h, i) => {
    const id = `heading-${i}`
    h.id = id
    return {
      id,
      text: h.textContent || '',
      level: parseInt(h.tagName[1] || '1'),
    }
  })
}

function scrollToHeading(id: string) {
  const el = document.getElementById(id)
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

// ==================== 数据加载 ====================
async function loadArticle() {
  const userId = Number(route.params.userId)
  const articleId = Number(route.params.articleId)

  if (!userId || !articleId) {
    loading.value = false
    return
  }

  try {
    const [detail, profile] = await Promise.all([
      getMarkdownArticleDetail(userId, articleId),
      getUserProfile(userId),
    ])

    article.value = detail.article
    contentMd.value = detail.contentMd || ''
    isOwner.value = detail.isOwner
    tagVOs.value = detail.tagVOs || []
    authorInfo.value = profile

    // 增量浏览量
    incrementArticleViews(articleId).catch(() => {})

    // 生成目录
    await nextTick()
    generateToc()
  } catch (e: any) {
    console.error('加载文章失败', e)
    if (e?.response?.status === 403) {
      ElMessage.error('无权查看该文章')
    }
    article.value = null
  } finally {
    loading.value = false
  }
}

// ==================== 操作 ====================
function toggleLike() {
  liked.value = !liked.value
}

async function handleStatusChange(status: string) {
  if (!article.value) return
  const newStatus = Number(status)
  try {
    const userId = Number(route.params.userId)
    await updateArticleStatus(userId, article.value.id, newStatus)
    article.value.status = newStatus
    ElMessage.success('状态已更新')
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

function goToEdit() {
  router.push(`/editor-v2`)
}

function goToAuthorProfile() {
  if (authorInfo.value) {
    router.push(`/Person`)
  }
}

function goToTag(slug: string) {
  router.push(`/tag-search?tag=${slug}`)
}

function formatTime(timeStr: string): string {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  return d.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  })
}

// ==================== 滚动监听（TOC 高亮） ====================
function onScroll() {
  if (tocList.value.length === 0) return
  const scrollTop = window.scrollY + 100
  for (let i = tocList.value.length - 1; i >= 0; i--) {
    const item = tocList.value[i]
    if (!item) continue
    const el = document.getElementById(item.id)
    if (el && el.offsetTop <= scrollTop) {
      activeTocIndex.value = i
      return
    }
  }
  activeTocIndex.value = 0
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadArticle()
  window.addEventListener('scroll', onScroll, { passive: true })
})

// 路由变化时重新加载
watch(() => route.params.articleId, () => {
  if (route.params.articleId) {
    loading.value = true
    loadArticle()
  }
})
</script>

<style scoped>
.article-detail-v2-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  display: grid;
  grid-template-columns: 240px 1fr 220px;
  gap: 24px;
  align-items: start;
}

/* === 左侧作者卡片 === */
.author-sidebar {
  position: sticky;
  top: 80px;
}

.author-card {
  text-align: center;
}

.author-header {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.author-avatar {
  cursor: pointer;
  margin-bottom: 12px;
}

.author-name {
  font-size: 16px;
  margin: 0 0 6px;
}

.author-intro {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.author-stats {
  display: flex;
  justify-content: space-around;
  margin: 16px 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-item .count {
  font-size: 18px;
  font-weight: 600;
}

.stat-item .label {
  font-size: 12px;
  color: #909399;
}

/* === 中间文章 === */
.article-main {
  min-width: 0;
}

.article-content-wrapper {
  background: #fff;
  border-radius: 8px;
  padding: 32px 40px;
  margin-bottom: 24px;
}

.article-title {
  font-size: 30px;
  font-weight: 700;
  margin: 0 0 16px;
  line-height: 1.3;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.article-tag {
  cursor: pointer;
}

.article-meta {
  font-size: 13px;
  color: #909399;
  margin-bottom: 16px;
}

.owner-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.article-cover {
  margin-bottom: 24px;
}

.article-cover img {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  border-radius: 8px;
}

/* Markdown 渲染样式 */
.markdown-body {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4) {
  margin-top: 24px;
  margin-bottom: 12px;
  font-weight: 600;
  line-height: 1.4;
}

.markdown-body :deep(h1) { font-size: 26px; }
.markdown-body :deep(h2) { font-size: 22px; }
.markdown-body :deep(h3) { font-size: 18px; }
.markdown-body :deep(h4) { font-size: 16px; }

.markdown-body :deep(p) {
  margin: 0 0 16px;
}

.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: 6px;
  margin: 12px 0;
}

.markdown-body :deep(pre) {
  background: #f6f8fa;
  border-radius: 6px;
  padding: 16px;
  overflow-x: auto;
}

.markdown-body :deep(code) {
  font-family: 'Menlo', 'Consolas', monospace;
  font-size: 14px;
}

.markdown-body :deep(p code) {
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 3px;
}

.markdown-body :deep(blockquote) {
  border-left: 4px solid #409eff;
  padding: 8px 16px;
  margin: 16px 0;
  background: #ecf5ff;
  border-radius: 0 4px 4px 0;
}

.markdown-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  border: 1px solid #e4e7ed;
  padding: 10px 14px;
  text-align: left;
}

.markdown-body :deep(th) {
  background: #f5f7fa;
  font-weight: 600;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 24px;
  margin: 0 0 16px;
}

.markdown-body :deep(li) {
  margin: 4px 0;
}

.markdown-body :deep(a) {
  color: #409eff;
  text-decoration: none;
}

.markdown-body :deep(a:hover) {
  text-decoration: underline;
}

.markdown-body :deep(hr) {
  border: none;
  border-top: 1px solid #e4e7ed;
  margin: 24px 0;
}

/* 点赞栏 */
.article-like-bar {
  text-align: center;
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

/* 评论区 */
.comments-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

/* === 右侧目录 === */
.toc-sidebar {
  position: sticky;
  top: 80px;
}

.toc-nav {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}

.toc-title {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 12px;
  color: #303133;
}

.toc-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.toc-item {
  font-size: 13px;
  color: #606266;
  padding: 4px 8px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.toc-item:hover {
  color: #409eff;
  background: #ecf5ff;
}

.toc-item.active {
  color: #409eff;
  font-weight: 500;
}

.toc-level-2 { padding-left: 16px; }
.toc-level-3 { padding-left: 28px; }
.toc-level-4 { padding-left: 40px; }

/* 响应式 */
@media (max-width: 1024px) {
  .page-content {
    grid-template-columns: 1fr;
  }
  .author-sidebar,
  .toc-sidebar {
    display: none;
  }
}
</style>
