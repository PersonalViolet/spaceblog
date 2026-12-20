<template>
  <div class="search-page">
    <div class="search-shell">
      <!-- 统一搜索卡片 -->
      <section class="search-card">
        <!-- 搜索框（内含类型选择器） -->
        <div class="card-search">
          <SearchBox
            mode="hero"
            placeholder="输入关键词，例如 Spring Boot"
            :key="route.fullPath"
            :initial-keyword="queryKeyword || tagQuery"
            :default-type="activeType"
            @search="onSearchBoxSubmit"
          />
        </div>

        <!-- 排序按钮组 -->
        <div class="sort-group" v-if="activeType === 'article'">
          <span class="sort-label">排序</span>
          <div class="sort-btns">
            <button
              v-for="opt in sortOptions"
              :key="opt.value"
              class="sort-btn"
              :class="{ active: sortBy === opt.value }"
              @click="selectSort(opt.value)"
            >
              {{ opt.label }}
            </button>
          </div>
        </div>

        <!-- 标签模式排序 -->
        <div class="sort-group" v-if="activeType === 'tag'">
          <span class="sort-label">排序</span>
          <div class="sort-btns">
            <button
              v-for="opt in tagSortOptions"
              :key="opt.value"
              class="sort-btn"
              :class="{ active: tagSortBy === opt.value }"
              @click="selectTagSort(opt.value)"
            >
              {{ opt.label }}
            </button>
          </div>
        </div>

        <!-- 分隔线 -->
        <hr v-if="queryKeyword || tagQuery" class="card-divider" />

        <!-- ========== 结果区域 ========== -->
        <!-- 结果头部 -->
        <div v-if="queryKeyword || tagQuery" class="results-header">
          <h2 class="results-heading">搜索结果</h2>
          <span v-if="tagQuery" class="results-count">
            标签：<em>{{ tagQuery }}</em> · {{ tagTotal }} 条
          </span>
          <span v-else-if="activeType === 'user'" class="results-count">{{ userTotal }} 条命中</span>
          <span v-else-if="activeType === 'article'" class="results-count">{{ total }} 条命中</span>
        </div>

        <section v-if="isCombined" class="combined-section">
          <h3>标签</h3>
          <span v-if="matchingTagsLoading" class="results-count">正在搜索标签…</span>
          <button v-else-if="matchingTagsFailed" class="retry-btn" @click="fetchMatchingTags">标签加载失败，重试</button>
          <span v-else-if="!matchingTags.length" class="results-count">没有匹配的标签</span>
          <div v-else class="tag-links">
            <RouterLink
              v-for="slug in matchingTags"
              :key="slug"
              :to="{ path: '/search', query: { keyword: slug, type: 'tag' } }"
            >#{{ slug }}</RouterLink>
          </div>
        </section>

        <div v-if="isCombined" class="group-title">
          <h3>用户</h3>
          <RouterLink
            v-if="userTotal > users.length"
            :to="{ path: '/search', query: { keyword: queryKeyword, type: 'user' } }"
          >查看全部 {{ userTotal }} 位用户 →</RouterLink>
        </div>
        <template v-if="isCombined || activeType === 'user'">
          <!-- 用户搜索错误 -->
          <div v-if="userErrorMessage" class="results-error">
            <p>{{ userErrorMessage }}</p>
            <button class="retry-btn" @click="reloadUserQuery">重试</button>
          </div>

          <!-- 用户搜索骨架屏 -->
          <span v-else-if="isCombined && userLoading" class="results-count">正在搜索用户…</span>
          <span v-else-if="isCombined && !users.length" class="results-count">没有匹配的用户</span>
          <div v-else-if="userLoading && users.length === 0" class="skeleton-list">
            <div v-for="n in 4" :key="n" class="skeleton-card">
              <div class="skeleton-line skeleton-line--title" />
              <div class="skeleton-line skeleton-line--body" />
              <div class="skeleton-line skeleton-line--body short" />
            </div>
          </div>

          <!-- 用户搜索结果为空 -->
          <div v-else-if="users.length === 0" class="results-placeholder">
            <div class="placeholder-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
                <circle cx="11" cy="11" r="8" />
                <path d="M21 21l-4.35-4.35" />
              </svg>
            </div>
            <p class="placeholder-text">没有匹配到用户，试试更换关键词</p>
          </div>

          <!-- 用户搜索结果列表 -->
          <div v-else class="user-result-grid">
            <UserCard
              v-for="user in users"
              :key="user.userId"
              :user="user"
              @click="(u, evt) => goToUserProfile(u.userId, evt)"
            />
            <div v-if="!isCombined" ref="loadMoreTriggerRef" class="load-more">
              <span v-if="userLoadingMore" class="load-more-text">正在加载更多...</span>
              <span v-else-if="!hasMore" class="load-more-text load-more-text--end">已加载全部结果</span>
            </div>
          </div>
        </template>

        <div v-if="isCombined" class="group-title articles-title">
          <h3>文章</h3>
          <RouterLink :to="{ path: '/search', query: { keyword: queryKeyword, type: 'article' } }">
            {{ total ? '查看全部 ' + total + ' 篇文章' : '文章搜索' }} →
          </RouterLink>
        </div>

        <template v-if="activeType !== 'user'">
          <!-- 错误（标签搜索） -->
          <div v-if="tagErrorMessage && activeType === 'tag'" class="results-error">
            <p>{{ tagErrorMessage }}</p>
            <button class="retry-btn" @click="reloadTagQuery">重试</button>
          </div>

          <!-- 错误（关键词搜索） -->
          <div v-else-if="errorMessage && activeType !== 'tag'" class="results-error">
            <p>{{ errorMessage }}</p>
            <button class="retry-btn" @click="reloadCurrentQuery">重试</button>
          </div>

          <!-- 空关键词 -->
          <div v-else-if="!queryKeyword && !tagQuery" class="results-placeholder">
            <div class="placeholder-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
                <circle cx="11" cy="11" r="8" />
                <path d="M21 21l-4.35-4.35" />
              </svg>
            </div>
            <p class="placeholder-text">输入关键词后开始搜索</p>
          </div>

          <!-- 骨架屏（关键词搜索） -->
          <div v-else-if="activeType !== 'tag' && loading && articles.length === 0" class="skeleton-list">
            <div v-for="n in 4" :key="n" class="skeleton-card">
              <div class="skeleton-line skeleton-line--title" />
              <div class="skeleton-line skeleton-line--body" />
              <div class="skeleton-line skeleton-line--body short" />
            </div>
          </div>

          <!-- 骨架屏（标签搜索） -->
          <div v-else-if="activeType === 'tag' && tagLoading && tagArticles.length === 0" class="skeleton-list">
            <div v-for="n in 4" :key="n" class="skeleton-card">
              <div class="skeleton-line skeleton-line--title" />
              <div class="skeleton-line skeleton-line--body" />
              <div class="skeleton-line skeleton-line--body short" />
            </div>
          </div>

          <!-- 空结果（关键词搜索） -->
          <div v-else-if="activeType !== 'tag' && articles.length === 0" class="results-placeholder">
            <div class="placeholder-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
                <circle cx="11" cy="11" r="8" />
                <path d="M21 21l-4.35-4.35" />
              </svg>
            </div>
            <p class="placeholder-text">没有匹配到文章，试试更换关键词</p>
          </div>

          <!-- 空结果（标签搜索） -->
          <div v-else-if="activeType === 'tag' && tagArticles.length === 0" class="results-placeholder">
            <div class="placeholder-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
                <circle cx="11" cy="11" r="8" />
                <path d="M21 21l-4.35-4.35" />
              </svg>
            </div>
            <p class="placeholder-text">该标签下暂无文章，试试其他标签</p>
          </div>

          <!-- 结果列表（关键词搜索） -->
          <div v-else-if="activeType !== 'tag'" class="result-list">
            <ArticlePreviewCard
              v-for="article in articles"
              :key="article.id"
              :article="toPreviewItem(article)"
              @click="(a, evt) => goToArticleDetail(a.authorId, a.id, evt)"
            />
            <div ref="loadMoreTriggerRef" class="load-more">
              <span v-if="loadingMore" class="load-more-text">正在加载更多...</span>
              <span v-else-if="!hasMore" class="load-more-text load-more-text--end">已加载全部结果</span>
            </div>
          </div>

          <!-- 结果列表（标签搜索） -->
          <div v-else class="result-list">
            <ArticlePreviewCard
              v-for="article in tagArticles"
              :key="article.id"
              :article="toTagPreviewItem(article)"
              @click="(a, evt) => goToArticleDetail(a.userCreateBy ?? a.user_create_by, a.id, evt)"
            />
            <div ref="loadMoreTriggerRef" class="load-more">
              <span v-if="tagLoadingMore" class="load-more-text">正在加载更多...</span>
              <span v-else-if="!hasMore" class="load-more-text load-more-text--end">已加载全部结果</span>
            </div>
          </div>
        </template>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useIntersectionObserver } from '@vueuse/core'
import { useRoute, useRouter } from 'vue-router'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import { ElMessage } from 'element-plus'
import SearchBox from '@/components/search/SearchBox.vue'
import ArticlePreviewCard from '@/components/ArticlePreviewCard.vue'
import type { ArticlePreviewItem } from '@/components/ArticlePreviewCard.vue'
import UserCard from '@/components/UserCard.vue'
import type { UserCardItem } from '@/components/UserCard.vue'
import {
  searchArticles,
  searchUsers,
  type ArticleSearchItem,
  type ArticleSearchQueryDTO,
  type ArticleSearchSortBy,
  type UserSearchItem,
  type UserSearchQueryDTO,
  type UserSearchType,
} from '@/api/search'
import { searchTags, filterArticlesByTag, type TagFilterArticleItem, type TagFilterSortBy, type TagFilterQueryDTO } from '@/api/tag'

// ======================== 类型 ========================

type SearchType = 'all' | 'article' | 'user' | 'tag'

interface SortOption {
  label: string
  value: ArticleSearchSortBy
}

// ======================== 常量 ========================

const DEFAULT_TYPE: SearchType = 'all'
const DEFAULT_SORT_BY: ArticleSearchSortBy = 'relevance'
const PAGE_LIMIT = 10

const sortOptions: SortOption[] = [
  { label: '相关度', value: 'relevance' },
  { label: '创建时间', value: 'createTime' },
  { label: '浏览量', value: 'views' },
  { label: '点赞量', value: 'likes' },
]

const tagSortOptions: SortOption[] = [
  { label: '创建时间', value: 'createTime' },
  { label: '点赞量', value: 'likes' },
]

// ======================== 标签搜索状态 ========================

const tagQuery = ref('')
const tagSortBy = ref<TagFilterSortBy>('createTime')
const tagArticles = ref<TagFilterArticleItem[]>([])
const tagTotal = ref(0)
const tagNextCreateTime = ref<number | null>(null)
const tagNextLikes = ref<number | null>(null)
const tagNextId = ref<number | null>(null)
const tagNoMore = ref(false)
const tagLoading = ref(false)
const tagLoadingMore = ref(false)
const tagErrorMessage = ref('')

// ======================== 路由 & 状态 ========================

const { navigate } = useSmartNavigate()
const router = useRouter()
const route = useRoute()

const queryKeyword = ref('')
const activeType = ref<SearchType>(DEFAULT_TYPE)
const isCombined = computed(() => activeType.value === 'all' && !!queryKeyword.value)
const sortBy = ref<ArticleSearchSortBy>(DEFAULT_SORT_BY)

const loading = ref(false)
const loadingMore = ref(false)
const errorMessage = ref('')

const articles = ref<ArticleSearchItem[]>([])
const total = ref(0)
const loadedCount = ref(0)
const nextOffset = ref<number>(0)
const hasMoreFromServer = ref(true)

// ======================== 用户搜索状态 ========================

const userLoading = ref(false)
const userLoadingMore = ref(false)
const userErrorMessage = ref('')
const users = ref<UserSearchItem[]>([])
const userTotal = ref(0)
const userLoadedCount = ref(0)
const userNextOffset = ref<number>(0)
const userHasMoreFromServer = ref(true)

const loadMoreTriggerRef = ref<HTMLElement | null>(null)

const hasMore = computed(() => {
  if (activeType.value === 'tag') return tagArticles.value.length > 0 && !tagNoMore.value
  if (activeType.value === 'user') {
    if (!userHasMoreFromServer.value) return false
    return userLoadedCount.value < userTotal.value
  }
  if (!hasMoreFromServer.value) return false
  return loadedCount.value < total.value
})

// ======================== 工具函数 ========================

function getQueryFirstValue(value: unknown): string {
  if (Array.isArray(value)) return value[0] || ''
  if (typeof value === 'string') return value
  return ''
}

function normalizeType(typeValue: string): SearchType {
  if (typeValue === 'tag' || typeValue === 'user' || typeValue === 'article') return typeValue
  return DEFAULT_TYPE
}

function normalizeSortBy(value: string): ArticleSearchSortBy {
  if (['createTime', 'views', 'likes', 'relevance'].includes(value)) {
    return value as ArticleSearchSortBy
  }
  return DEFAULT_SORT_BY
}

// ======================== 交互处理 ========================

function toPreviewItem(item: ArticleSearchItem): ArticlePreviewItem {
  return {
    id: item.id,
    title: item.title,
    summary: item.summary,
    coverAssetUrl: item.coverAssetUrl,
    author: item.author,
    authorId: item.authorId,
    highlightTitle: item.highlightTitle,
    highlightSummary: item.highlightSummary,
    views: item.views,
    stars: item.stars,
    likes: item.likes,
    publishedAt: item.publishedAt,
    createTime: item.createTime,
  }
}

function toTagPreviewItem(item: TagFilterArticleItem): ArticlePreviewItem {
  return {
    id: item.id,
    title: item.title,
    summary: item.summary,
    coverAssetUrl: item.coverAssetUrl,
    username: item.username,
    userCreateBy: item.userCreateBy,
    views: item.views,
    stars: item.stars,
    likes: item.likes,
    publishedAt: item.publishedAt,
    createTime: item.createTime,
  }
}

function goToArticleDetail(authorId: number | string | null | undefined, articleId: number | string, event?: MouseEvent) {
  const uid = Number(authorId)
  if (!Number.isFinite(uid) || uid <= 0) {
    ElMessage.warning('缺少作者信息，暂无法打开文章详情')
    return
  }
  navigate(`/article/${uid}/${articleId}`, event)
}

function onSearchBoxSubmit(keyword: string, type?: string) {
  if (!keyword) {
    ElMessage.warning('请输入关键词')
    return
  }

  const resolvedType = normalizeType(type || activeType.value)
  router.push({
    path: '/search',
    query: { keyword, type: resolvedType, sortBy: resolvedType === 'article' ? sortBy.value : undefined },
  })
}

function selectSort(value: ArticleSearchSortBy) {
  sortBy.value = value
  if (!queryKeyword.value || activeType.value !== 'article') return
  router.replace({
    path: '/search',
    query: { keyword: queryKeyword.value, type: activeType.value, sortBy: value },
  })
}

function selectTagSort(value: ArticleSearchSortBy) {
  queryVersion++
  tagSortBy.value = value as TagFilterSortBy
  if (!tagQuery.value) return
  fetchTagResults(true)
}

// ======================== 数据获取 ========================

function resetArticleResultState() {
  articles.value = []
  total.value = 0
  loadedCount.value = 0
  nextOffset.value = 0
  hasMoreFromServer.value = true
}

async function fetchArticleResults(isInitialFetch: boolean) {
  const version = queryVersion
  if (!queryKeyword.value) {
    resetArticleResultState()
    return
  }

  if (isInitialFetch) {
    loading.value = true
    errorMessage.value = ''
    hasMoreFromServer.value = true
    resetArticleResultState()
  } else {
    if (!hasMore.value || loadingMore.value || loading.value) return
    loadingMore.value = true
  }

  try {
    const params: ArticleSearchQueryDTO = {
      keyword: queryKeyword.value,
      sortBy: sortBy.value,
      limit: PAGE_LIMIT,
      offset: isInitialFetch ? 0 : nextOffset.value,
    }

    const response = await searchArticles(params)
    if (version !== queryVersion) return
    const incomingRecords = response.records || []

    total.value = response.total || 0
    nextOffset.value = response.offset ?? 0
    hasMoreFromServer.value = response.hasMore ?? false

    if (incomingRecords.length === 0) {
      hasMoreFromServer.value = false
      return
    }

    const deduplicated = incomingRecords.filter(
      (item) => !articles.value.some((record) => record.id === item.id),
    )

    articles.value = isInitialFetch ? deduplicated : [...articles.value, ...deduplicated]
    loadedCount.value = articles.value.length

    if (loadedCount.value >= total.value) {
      hasMoreFromServer.value = false
    }
  } catch (error) {
    if (version !== queryVersion) return
    console.error('获取搜索结果失败:', error)
    errorMessage.value = '搜索请求失败，请稍后重试'
  } finally {
    if (version === queryVersion) {
      loading.value = false
      loadingMore.value = false
    }
  }
}

function reloadCurrentQuery() {
  if (!queryKeyword.value) return
  fetchArticleResults(true)
}

function loadMore() {
  if (activeType.value === 'tag') {
    fetchTagResults(false)
    return
  }
  if (activeType.value === 'user') {
    fetchUserResults(false)
    return
  }
  fetchArticleResults(false)
}

// ======================== 标签搜索 ========================

function resetTagResultState() {
  tagTotal.value = 0
  tagArticles.value = []
  tagNextCreateTime.value = null
  tagNextLikes.value = null
  tagNextId.value = null
  tagNoMore.value = false
}

// ======================== 用户搜索 ========================

function resetUserResultState() {
  users.value = []
  userTotal.value = 0
  userLoadedCount.value = 0
  userNextOffset.value = 0
  userHasMoreFromServer.value = true
}

async function fetchUserResults(isInitialFetch: boolean) {
  const version = queryVersion
  if (!queryKeyword.value) {
    resetUserResultState()
    return
  }

  if (isInitialFetch) {
    userLoading.value = true
    userErrorMessage.value = ''
    userHasMoreFromServer.value = true
    resetUserResultState()
  } else {
    if (!hasMore.value || userLoadingMore.value || userLoading.value) return
    userLoadingMore.value = true
  }

  // 智能判断搜索类型：纯数字 → 按 ID 搜索，否则按用户名搜索
  const searchType: UserSearchType = /^\d+$/.test(queryKeyword.value.trim()) ? 'id' : 'username'

  try {
    const params: UserSearchQueryDTO = {
      keyword: queryKeyword.value,
      searchType,
      limit: activeType.value === 'all' ? 4 : PAGE_LIMIT,
      offset: isInitialFetch ? 0 : userNextOffset.value,
    }

    const response = await searchUsers(params)
    if (version !== queryVersion) return
    const incomingRecords = response.records || []

    userTotal.value = response.total || 0
    userNextOffset.value = response.offset ?? 0
    userHasMoreFromServer.value = response.hasMore ?? false

    if (incomingRecords.length === 0) {
      userHasMoreFromServer.value = false
      return
    }

    const deduplicated = incomingRecords.filter(
      (item) => !users.value.some((u) => u.userId === item.userId),
    )

    users.value = isInitialFetch ? deduplicated : [...users.value, ...deduplicated]
    userLoadedCount.value = users.value.length

    if (userLoadedCount.value >= userTotal.value) {
      userHasMoreFromServer.value = false
    }
  } catch (error) {
    if (version !== queryVersion) return
    console.error('获取用户搜索结果失败:', error)
    userErrorMessage.value = '搜索请求失败，请稍后重试'
  } finally {
    if (version === queryVersion) {
      userLoading.value = false
      userLoadingMore.value = false
    }
  }
}

function reloadUserQuery() {
  if (!queryKeyword.value) return
  fetchUserResults(true)
}

function goToUserProfile(userId: number, event?: MouseEvent) {
  navigate(`/Person?userId=${userId}`, event)
}

function parseTagCursor(v: unknown): number | null {
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

async function fetchTagResults(isInitial: boolean) {
  const version = queryVersion
  if (!tagQuery.value) {
    resetTagResultState()
    return
  }

  if (isInitial) {
    tagLoading.value = true
    tagErrorMessage.value = ''
    resetTagResultState()
  } else {
    if (!hasMore.value || tagLoadingMore.value || tagLoading.value) return
    tagLoadingMore.value = true
  }

  try {
    const params: TagFilterQueryDTO = {
      targetType: 'article',
      tag: tagQuery.value,
      sortBy: tagSortBy.value,
      limit: PAGE_LIMIT,
      ...(isInitial ? {} : {
        ...(tagSortBy.value === 'createTime'
          ? { lastCreateTime: tagNextCreateTime.value ?? undefined, lastId: tagNextId.value ?? undefined }
          : { lastLikes: tagNextLikes.value ?? undefined, lastId: tagNextId.value ?? undefined }
        ),
      }),
    }

    const res = await filterArticlesByTag(params)
    if (version !== queryVersion) return
    const records = res.records || []

    tagNextCreateTime.value = parseTagCursor(res.createTime)
    tagNextLikes.value = parseTagCursor(res.likes)
    tagNextId.value = parseTagCursor(res.id)

    if (records.length === 0) {
      tagNoMore.value = true
      return
    }

    const deduped = records.filter((r) => !tagArticles.value.some((a) => a.id === r.id))
    tagArticles.value = isInitial ? deduped : [...tagArticles.value, ...deduped]
    tagTotal.value = tagArticles.value.length

    if (records.length < PAGE_LIMIT) tagNoMore.value = true
  } catch (err) {
    if (version !== queryVersion) return
    console.error('标签搜索失败:', err)
    tagErrorMessage.value = '标签搜索失败，请稍后重试'
  } finally {
    if (version === queryVersion) {
      tagLoading.value = false
      tagLoadingMore.value = false
    }
  }
}

function reloadTagQuery() {
  if (!tagQuery.value) return
  fetchTagResults(true)
}

let queryVersion = 0
const matchingTags = ref<string[]>([])
const matchingTagsLoading = ref(false)
const matchingTagsFailed = ref(false)

async function fetchMatchingTags() {
  const version = queryVersion
  matchingTags.value = []
  matchingTagsLoading.value = true
  matchingTagsFailed.value = false
  try {
    const tags = await searchTags(queryKeyword.value)
    if (version === queryVersion) matchingTags.value = tags
  } catch {
    if (version === queryVersion) matchingTagsFailed.value = true
  } finally {
    if (version === queryVersion) matchingTagsLoading.value = false
  }
}

// ======================== 路由监听 ========================

watch(
  () => route.query,
  () => {
    const currentKeyword = getQueryFirstValue(route.query.keyword).trim()
    queryVersion++
    activeType.value = normalizeType(getQueryFirstValue(route.query.type))
    sortBy.value = activeType.value === 'article'
      ? normalizeSortBy(getQueryFirstValue(route.query.sortBy))
      : DEFAULT_SORT_BY
    tagSortBy.value = 'createTime'
    tagQuery.value = activeType.value === 'tag' ? currentKeyword : ''
    queryKeyword.value = activeType.value === 'tag' ? '' : currentKeyword
    resetArticleResultState()
    resetUserResultState()
    resetTagResultState()
    errorMessage.value = userErrorMessage.value = tagErrorMessage.value = ''
    loading.value = userLoading.value = tagLoading.value = false
    loadingMore.value = userLoadingMore.value = tagLoadingMore.value = false

    if (!currentKeyword) return
    if (activeType.value === 'tag') {
      fetchTagResults(true)
      return
    }
    if (activeType.value === 'all') fetchMatchingTags()
    if (activeType.value !== 'article') fetchUserResults(true)
    if (activeType.value !== 'user') fetchArticleResults(true)
  },
  { immediate: true },
)

// ======================== 无限滚动 ========================

useIntersectionObserver(
  loadMoreTriggerRef,
  ([entry]) => {
    if (entry?.isIntersecting) loadMore()
  },
  { threshold: 0.1 },
)
</script>

<style scoped>
/* ======================== 页面基础 ======================== */
.search-page {
  min-height: calc(100dvh - 64px);
  background: var(--el-fill-color-light);
  padding: 60px 20px 64px;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'SF Pro Text', 'Helvetica Neue', sans-serif;
  -webkit-font-smoothing: antialiased;
}

.search-shell {
  max-width: 800px;
  margin: 0 auto;
}

/* ======================== 统一搜索卡片 ======================== */
.search-card {
  border-radius: 20px;
  padding: 32px 32px 28px;
  background: color-mix(in srgb, var(--el-bg-color-overlay) 72%, transparent);
  backdrop-filter: blur(40px) saturate(180%);
  -webkit-backdrop-filter: blur(40px) saturate(180%);
  border: 1px solid var(--el-border-color-light);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

/* ---- 搜索框 ---- */
.card-search {
  width: 100%;
}

/* ---- 排序按钮组 ---- */
.sort-group {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 20px;
}

.sort-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
  flex-shrink: 0;
}

.sort-btns {
  display: flex;
  gap: 2px;
  background: var(--el-fill-color);
  border-radius: 8px;
  padding: 3px;
}

.sort-btn {
  padding: 5px 14px;
  font-size: 12px;
  font-weight: 500;
  color: var(--el-text-color-regular);
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.18s ease;
  white-space: nowrap;
}

.sort-btn:hover:not(.active) {
  color: var(--el-color-primary);
  background: rgba(0, 122, 255, 0.08);
}

.sort-btn.active {
  color: var(--el-text-color-primary);
  background: var(--el-bg-color);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08), 0 1px 2px rgba(0, 0, 0, 0.04);
}

/* ---- 分隔线 ---- */
.card-divider {
  margin: 24px 0 20px;
  border: none;
  border-top: 1px solid var(--el-border-color-light);
}

/* ======================== 结果头部 ======================== */
.results-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 20px;
}

.results-heading {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  letter-spacing: -0.022em;
}

.results-count {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

/* ======================== 占位 / 空状态 / 错误 ======================== */
.results-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48px 0;
  gap: 16px;
}

.placeholder-icon {
  color: var(--el-text-color-secondary);
}

.placeholder-text {
  margin: 0;
  font-size: 15px;
  color: var(--el-text-color-secondary);
}

.results-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 0;
  gap: 12px;
  color: #ff3b30;
  font-size: 14px;
}

.results-error p {
  margin: 0;
}

.retry-btn {
  padding: 6px 16px;
  font-size: 13px;
  font-weight: 500;
  color: #ff3b30;
  background: transparent;
  border: 1px solid rgba(255, 59, 48, 0.3);
  border-radius: 6px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.2s ease;
}

.retry-btn:hover {
  background: rgba(255, 59, 48, 0.06);
}

/* ======================== 骨架屏 ======================== */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  padding: 20px;
  border-radius: 14px;
  background: var(--el-fill-color);
}

.skeleton-line {
  height: 14px;
  border-radius: 7px;
  background: var(--el-fill-color);
  animation: shimmer 1.6s ease-in-out infinite;
}

.skeleton-line--title {
  width: 55%;
  height: 18px;
  margin-bottom: 12px;
}

.skeleton-line--body {
  width: 100%;
  margin-bottom: 8px;
}

.skeleton-line--body.short {
  width: 70%;
}

@keyframes shimmer {
  0% { opacity: 1; }
  50% { opacity: 0.4; }
  100% { opacity: 1; }
}

.combined-section {
  margin-bottom: 24px;
}

.combined-section h3,
.group-title h3 {
  margin: 0;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.group-title,
.tag-links {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.group-title {
  justify-content: space-between;
  margin-bottom: 12px;
}

.articles-title {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-light);
}

.group-title a,
.tag-links a {
  font-size: 14px;
  color: var(--el-color-primary);
  text-decoration: none;
}

.group-title a:hover {
  text-decoration: underline;
}

.combined-section h3 {
  margin-bottom: 12px;
}

.tag-links a {
  padding: 6px 12px;
  background: var(--el-color-primary-light-9);
  border-radius: 16px;
  overflow-wrap: anywhere;
}

.tag-links a:hover {
  background: var(--el-color-primary-light-7);
}

/* ======================== 结果列表 ======================== */
.result-list {
  display: flex;
  flex-direction: column;
}

/* 用户搜索结果：两列网格 */
.user-result-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.user-result-grid .load-more {
  grid-column: 1 / -1;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 64px;
}

.load-more-text {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.load-more-text--end {
  color: var(--el-text-color-secondary);
}

/* ======================== 移动端适配 ======================== */
@media (max-width: 768px) {
  .search-page {
    padding: 20px 12px 48px;
  }

  .search-card {
    padding: 20px 16px 18px;
    border-radius: 16px;
  }

  .sort-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .results-heading {
    font-size: 18px;
  }

  .results-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }

  .user-result-grid {
    grid-template-columns: 1fr;
  }
}
</style>
