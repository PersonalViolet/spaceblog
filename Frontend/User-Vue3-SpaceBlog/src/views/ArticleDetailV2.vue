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
              @click="goToAuthorProfile($event)"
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
              <span class="count">{{ authorInfo.likeCount || 0 }}</span>
              <span class="label">获赞</span>
            </div>
            <div class="stat-item">
              <span class="count">{{ authorInfo.starCount || 0 }}</span>
              <span class="label">收藏</span>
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

            <!-- 移动端作者信息 -->
            <div class="mobile-author-bar" v-if="authorInfo" @click="goToAuthorProfile($event)">
              <el-avatar
                :size="40"
                :src="authorInfo.avatarUrl || defaultAvatar"
                class="mobile-author-avatar"
              />
              <div class="mobile-author-text">
                <span class="mobile-author-name">{{ authorInfo.username }}</span>
                <span class="mobile-author-stats">
                  {{ authorInfo.articleCount || 0 }} 文章 · {{ authorInfo.likeCount || 0 }} 获赞
                </span>
              </div>
            </div>

            <!-- 标签 -->
            <div class="article-tags" v-if="tagVOs.length > 0">
              <el-tag
                v-for="tag in tagVOs"
                :key="tag.id"
                size="small"
                class="article-tag"
                @click="goToTag(tag.displayName, $event)"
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
              <span>· {{ displayLikes }} 赞</span>
              <span>· {{ displayStars }} 收藏</span>
            </div>

            <!-- 移动端目录已移至 Header 显示 -->

            <!-- 作者操作 -->
            <div class="owner-actions" v-if="isOwner">
              <el-button text type="primary" @click="goToEdit($event)">编辑</el-button>
              <el-tag v-if="article.isShow === 0" type="warning">管理员已隐藏 · 仅自己可见</el-tag>
              <el-dropdown v-else @command="handleStatusChange">
                <el-button text type="info">
                  {{ statusLabel }}
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="0">草稿</el-dropdown-item>
                    <el-dropdown-item command="1">发布</el-dropdown-item>
<!--                    <el-dropdown-item command="2">归档</el-dropdown-item>-->
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <DeleteArticleButton :article-id="article.id" />
            </div>

            <!-- 封面图 -->
            <div v-if="article.coverAssetUrl" class="article-cover" @click="openImageViewer([article.coverAssetUrl || ''])">
              <img :src="article.coverAssetUrl" :alt="article.title" />
            </div>

            <!-- Markdown 渲染内容 -->
            <div
              class="article-body markdown-body"
              v-html="renderedMarkdown"
              ref="articleBodyRef"
              @click="onBodyClick"
            />

            <!-- 点赞 & 收藏 -->
            <div class="article-like-bar">
              <el-button
                :type="liked ? 'primary' : 'default'"
                size="large"
                round
                :loading="likeLoading"
                @click="toggleLike"
              >
                <!-- 大拇指 SVG 图标 -->
                <svg
                  class="thumbs-up-icon"
                  :class="{ filled: liked }"
                  viewBox="0 0 24 24"
                  width="18"
                  height="18"
                  fill="none"
                  stroke="currentColor"
                  stroke-width="2"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                >
                  <path d="M7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3m7-2V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3H14Z"/>
                </svg>
                赞 {{ displayLikes }}
              </el-button>
              <el-button
                :type="starred ? 'warning' : 'default'"
                size="large"
                round
                :loading="starLoading"
                @click="toggleStar"
              >
                <el-icon><Star /></el-icon>
                收藏 {{ displayStars }}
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
              :key="item.id"
              :class="['toc-item', `toc-level-${item.level}`, { active: activeTocIndex === index }]"
              @click="scrollToHeading(item.id)"
            >
              {{ item.text }}
            </li>
          </ul>
        </nav>
      </div>
    </div>

    <!-- 图片查看器：点击正文/封面图片放大预览 -->
    <el-image-viewer
      v-if="viewerVisible"
      :url-list="viewerUrls"
      :initial-index="viewerIndex"
      @close="viewerVisible = false"
    />
  </div>
</template>

<script setup lang="ts">
import DeleteArticleButton from '@/components/DeleteArticleButton.vue'
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch, defineAsyncComponent } from 'vue'
import { useRoute } from 'vue-router'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import { Star, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import { getMarkdownArticleDetail } from '@/api/article/articleEditorV2Api'
import { updateArticleStatus, incrementArticleViews, toggleArticleLike, toggleArticleStar, getArticleLikeStatus, getArticleStarStatus } from '@/api/article/userArticleApi'
import { getUserProfile } from '@/api/user/UserProfileApi'
import { useUserStore } from '@/stores/user'
import { useArticleTocStore, type TocItem } from '@/stores/articleToc'
import { openLogin } from '@/utils/authModal'
import type { ArticleMarkdownDetailVO, TagVO, Article } from '@/api/article/articleEditorV2Api'
import type { UserProfileVO } from '@/api/user/UserProfileApi'
import defaultAvatar from '@/assets/icons/defaultAvatar.svg'

// 评论区懒加载：正文渲染完成前无需加载评论区代码，缩小首屏 chunk
const Comment = defineAsyncComponent(() => import('@/components/Comment.vue'))

// ==================== 路由 ====================
const route = useRoute()
const { navigate } = useSmartNavigate()
const userStore = useUserStore()

// ==================== Markdown 渲染（按需加载） ====================
// markdown-it + highlight.js 体积较大，拆成独立 chunk 动态加载：
// 页面首屏与文章详情请求无需等待解析这些库，可与请求并行下载。
// 渲染库内部只注册了常用代码语言，避免打包 highlight.js 全部约 190 种语言。
interface MarkdownRenderer {
  render(mdText: string): string
}
let markdownRendererPromise: Promise<MarkdownRenderer> | null = null

function getMarkdownRenderer(): Promise<MarkdownRenderer> {
  if (!markdownRendererPromise) {
    markdownRendererPromise = import('@/utils/markdownRenderer').then((m) => m.createMarkdownRenderer())
  }
  return markdownRendererPromise
}

// ==================== 状态 ====================
const loading = ref(true)
const article = ref<Article | null>(null)
const contentMd = ref('')
const renderedMarkdown = ref('')
const isOwner = ref(false)
const tagVOs = ref<TagVO[]>([])
const authorInfo = ref<UserProfileVO | null>(null)
const liked = ref(false)
const starred = ref(false)
const likeLoading = ref(false)
const starLoading = ref(false)
const articleBodyRef = ref<HTMLElement | null>(null)
const tocStore = useArticleTocStore()

// ==================== 图片放大 ====================
const viewerVisible = ref(false)
const viewerIndex = ref(0)
const viewerUrls = ref<string[]>([])

function openImageViewer(urls: string[], index = 0) {
  const validUrls = urls.filter(Boolean)
  if (validUrls.length === 0) return
  viewerUrls.value = validUrls
  viewerIndex.value = Math.max(0, Math.min(index, validUrls.length - 1))
  viewerVisible.value = true
}

// 点击正文图片放大：收集正文中所有图片，从被点击的图片开始浏览
function onBodyClick(event: MouseEvent) {
  if (!articleBodyRef.value) return
  const target = event.target as HTMLElement
  const img = target.closest('img')
  if (!img) return
  const images = Array.from(articleBodyRef.value.querySelectorAll('img'))
  const urls = images.map((i) => i.getAttribute('src') || '').filter(Boolean)
  if (urls.length === 0) return
  const index = images.findIndex((i) => i === img)
  openImageViewer(urls, index)
}

// ==================== 计算属性 ====================
const displayLikes = computed(() => {
  return article.value?.likes || 0
})

const displayStars = computed(() => {
  return article.value?.stars || 0
})

const statusLabel = computed(() => {
  const map: Record<number, string> = { 0: '草稿', 1: '已发布', 2: '已归档' }
  return map[article.value?.status ?? 0] || '未知'
})

// ==================== 目录生成 ====================
const tocList = ref<TocItem[]>([])
const activeTocIndex = ref(0)

function generateToc() {
  if (!articleBodyRef.value) return
  const headings = articleBodyRef.value.querySelectorAll('h1, h2, h3, h4')
  tocList.value = Array.from(headings).map((h, i) => {
    const id = `heading-${h.tagName.toLowerCase()}-${i}`
    h.id = id
    return {
      id,
      text: h.textContent || '',
      level: parseInt(h.tagName[1] || '1'),
    }
  })
  // 同步目录到全局 store，Header 移动端目录据此渲染
  tocStore.setToc(tocList.value)
}

// 监听渲染后的 Markdown 变化，DOM 更新后重新生成目录
watch(renderedMarkdown, async () => {
  await nextTick()
  await nextTick() // 等 v-html 渲染完成
  generateToc()
})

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

  // 作者信息与正文并行请求，但作者信息不阻塞正文渲染
  getUserProfile(userId).then((profile) => {
    authorInfo.value = profile
  }).catch(() => {})

  try {
    const detail = await getMarkdownArticleDetail(userId, articleId)

    article.value = detail.article
    contentMd.value = detail.contentMd || ''
    isOwner.value = detail.isOwner
    tagVOs.value = detail.tagVOs || []

    // 异步渲染 Markdown（渲染库动态加载，不阻塞详情请求）
    if (detail.contentMd) {
      renderMarkdown(articleId, detail.contentMd)
    }

    // 增量浏览量
    incrementArticleViews(articleId).catch(() => {})

    // 获取点赞/收藏状态
    getArticleLikeStatus(articleId).then((s: boolean) => { liked.value = s }).catch(() => {})
    getArticleStarStatus(articleId).then((s: boolean) => { starred.value = s }).catch(() => {})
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

// 异步渲染 Markdown：渲染库首次使用时才加载，避免阻塞首屏
async function renderMarkdown(articleId: number, content: string) {
  const renderer = await getMarkdownRenderer()
  // 快速切换文章时丢弃过期渲染结果，防止串台
  if (Number(route.params.articleId) !== articleId) return
  renderedMarkdown.value = renderer.render(content)
}

// ==================== 操作 ====================
async function toggleLike() {
  if (!article.value || likeLoading.value) return
  if (!userStore.userInfo?.id) {
    ElMessage.warning('请先登录')
    openLogin({ source: 'article-like' })
    return
  }
  likeLoading.value = true
  try {
    // 已点赞则取消(isLike=false)，未点赞则点赞(isLike=true)
    const newLikeState = !liked.value
    const result = await toggleArticleLike(article.value.id, newLikeState)
    liked.value = result
    // 更新文章点赞数（乐观更新）
    if (article.value.likes !== undefined) {
      article.value.likes += result ? 1 : -1
    }
  } catch {
    // 拦截器已处理错误提示
  } finally {
    likeLoading.value = false
  }
}

async function toggleStar() {
  if (!article.value || starLoading.value) return
  if (!userStore.userInfo?.id) {
    ElMessage.warning('请先登录')
    openLogin({ source: 'article-star' })
    return
  }
  starLoading.value = true
  try {
    // 已收藏则取消(isLike=false)，未收藏则收藏(isLike=true)
    const newStarState = !starred.value
    const result = await toggleArticleStar(article.value.id, newStarState)
    starred.value = result
    // 更新文章收藏数（乐观更新）
    if (article.value.stars !== undefined) {
      article.value.stars += result ? 1 : -1
    }
  } catch {
    // 拦截器已处理错误提示
  } finally {
    starLoading.value = false
  }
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
    // 拦截器已处理错误提示
  }
}

function goToEdit(event?: MouseEvent) {
  if (!article.value) return
  const userId = route.params.userId
  navigate(`/editor-v2?articleId=${article.value.id}&userId=${userId}`, event)
}

function goToAuthorProfile(event?: MouseEvent) {
  if (authorInfo.value) {
    navigate(`/Person?userId=${authorInfo.value.userId}`, event)
  }
}

function goToTag(slug: string, event?: MouseEvent) {
  navigate({ path: '/search', query: { type: 'tag', keyword: slug } }, event)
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
      tocStore.setActive(i)
      return
    }
  }
  activeTocIndex.value = 0
  tocStore.setActive(0)
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadArticle()
  window.addEventListener('scroll', onScroll, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  tocStore.clear()
})

// 路由变化时重新加载
watch(() => route.params.articleId, () => {
  if (route.params.articleId) {
    loading.value = true
    tocList.value = []
    tocStore.clear()
    loadArticle()
  }
})
</script>

<style scoped>
.article-detail-v2-page {
  min-height: 100vh;
  background: var(--el-fill-color-light);
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  display: grid;
  grid-template-columns: 240px 1fr 220px;
  gap: 24px;
}

/* === 左侧作者卡片 === */
.author-sidebar {
  position: sticky;
  top: 80px;
  align-self: start;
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
  color: var(--el-text-color-secondary);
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
  color: var(--el-text-color-secondary);
}

/* === 中间文章 === */
.article-main {
  min-width: 0;
  align-self: start;
}

.article-content-wrapper {
  background: var(--el-bg-color);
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
  color: var(--el-text-color-secondary);
  margin-bottom: 16px;
}

.owner-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--el-border-color-light);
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
  color: var(--el-text-color-primary);
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4) {
  margin-top: 24px;
  margin-bottom: 12px;
  font-weight: 600;
  line-height: 1.4;
  /* 从 Header 目录跳转时，避免标题被固定顶栏遮挡 */
  scroll-margin-top: 76px;
}

.markdown-body :deep(h1) { font-size: 26px; }
.markdown-body :deep(h2) { font-size: 22px; }
.markdown-body :deep(h3) { font-size: 18px; }
.markdown-body :deep(h4) { font-size: 16px; }

.markdown-body :deep(p) {
  margin: 0 0 16px;
}

.markdown-body :deep(img) {
  /* 默认缩小展示：不撑满整栏，居中显示；点击可放大查看原图 */
  max-width: 78%;
  max-height: 380px;
  width: auto;
  height: auto;
  display: block;
  margin: 16px auto;
  border-radius: 6px;
  cursor: zoom-in;
  border: 1px solid var(--el-border-color-light);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.markdown-body :deep(pre) {
  background: var(--el-fill-color-light);
  border-radius: 6px;
  padding: 16px;
  overflow-x: auto;
}

.markdown-body :deep(code) {
  font-family: 'Menlo', 'Consolas', monospace;
  font-size: 14px;
}

.markdown-body :deep(p code) {
  background: var(--el-fill-color);
  padding: 2px 6px;
  border-radius: 3px;
}

.markdown-body :deep(blockquote) {
  border-left: 4px solid #409eff;
  padding: 8px 16px;
  margin: 16px 0;
  background: var(--el-color-primary-light-9);
  border-radius: 0 4px 4px 0;
}

.markdown-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  border: 1px solid var(--el-border-color-light);
  padding: 10px 14px;
  text-align: left;
}

.markdown-body :deep(th) {
  background: var(--el-fill-color-light);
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
  border-top: 1px solid var(--el-border-color-light);
  margin: 24px 0;
}

/* 点赞 & 收藏栏 */
.article-like-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-light);
}

/* 大拇指图标 */
.thumbs-up-icon {
  transition: all 0.2s;
}
.thumbs-up-icon.filled {
  fill: currentColor;
  stroke: none;
}

/* 评论区 */
.comments-section {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 24px;
}

/* === 右侧目录 === */
.toc-sidebar {
  position: sticky;
  top: 80px;
  align-self: start;
}

.toc-nav {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 16px;
}

.toc-title {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 12px;
  color: var(--el-text-color-primary);
}

.toc-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.toc-item {
  font-size: 13px;
  color: var(--el-text-color-regular);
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
  background: var(--el-color-primary-light-9);
}

.toc-item.active {
  color: #409eff;
  font-weight: 500;
}

.toc-level-2 { padding-left: 16px; }
.toc-level-3 { padding-left: 28px; }
.toc-level-4 { padding-left: 40px; }

/* === 移动端作者信息（默认隐藏） === */
.mobile-author-bar {
  display: none;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, var(--el-color-primary-light-9), var(--el-color-primary-light-8));
  border-radius: 10px;
  border: 1px solid var(--el-border-color-light);
  cursor: pointer;
  transition: background 0.2s;
}

.mobile-author-bar:hover {
  background: linear-gradient(135deg, var(--el-color-primary-light-8), var(--el-color-primary-light-7));
}

.mobile-author-avatar {
  flex-shrink: 0;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.mobile-author-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.mobile-author-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.mobile-author-stats {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* 响应式 */
@media (max-width: 1024px) {
  .page-content {
    grid-template-columns: 1fr;
  }
  .author-sidebar,
  .toc-sidebar {
    display: none;
  }

  /* 移动端显示作者信息 */
  .mobile-author-bar {
    display: flex;
  }
}

/* 移动端：文章与评论更宽松易读 */
@media (max-width: 768px) {
  /* 收窄外层留白，让正文获得更多行宽 */
  .page-content {
    padding: 8px;
    gap: 12px;
  }

  .article-content-wrapper {
    padding: 18px 14px;
    border-radius: 8px;
  }

  .article-title {
    font-size: 22px;
    line-height: 1.35;
  }

  .article-meta {
    font-size: 13px;
    line-height: 1.8;
  }

  .markdown-body {
    /* 移动端保持可读字号，不因屏幕变窄而缩小 */
    font-size: 16px;
    line-height: 1.8;
  }

  /* 移动端图片全宽展示，避免缩得太小 */
  .markdown-body :deep(img) {
    max-width: 100%;
    max-height: 300px;
  }

  .article-like-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .article-like-bar .el-button {
    width: 100%;
    margin-left: 0;
  }

  /* 评论区：减小内边距，给评论内容更多空间 */
  .comments-section {
    padding: 12px;
    border-radius: 8px;
  }
}
</style>

<style>
/* 修复 el-main 的 overflow: auto 导致 sticky 目录失效的问题 */
/* el-main 创建了独立的滚动容器，使得其内部的 position:sticky 无法相对窗口固定 */
main:has(.article-detail-v2-page) {
  overflow: visible;
}

/* 移动端去掉 el-main 默认的 20px 内边距，正文可用的行宽最大化 */
@media (max-width: 768px) {
  main:has(.article-detail-v2-page) {
    padding: 0;
  }
}
</style>
