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
            :search-types="searchTypeOptions"
            default-type="article"
            @search="onSearchBoxSubmit"
          />
        </div>

        <!-- 排序按钮组 -->
        <div class="sort-group" v-if="effectiveMode === 'article'">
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
        <div class="sort-group" v-if="effectiveMode === TAG_SEARCH_TYPE">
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

        <!-- ========== 用户搜索结果 ========== -->
        <template v-if="activeType === 'user'">
          <!-- 用户搜索错误 -->
          <div v-if="userErrorMessage" class="results-error">
            <p>{{ userErrorMessage }}</p>
            <button class="retry-btn" @click="reloadUserQuery">重试</button>
          </div>

          <!-- 用户搜索骨架屏 -->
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
            <div ref="loadMoreTriggerRef" class="load-more">
              <span v-if="userLoadingMore" class="load-more-text">正在加载更多...</span>
              <span v-else-if="!hasMore" class="load-more-text load-more-text--end">已加载全部结果</span>
            </div>
          </div>
        </template>

        <!-- 错误（标签搜索） -->
        <div v-else-if="tagErrorMessage && effectiveMode === TAG_SEARCH_TYPE" class="results-error">
          <p>{{ tagErrorMessage }}</p>
          <button class="retry-btn" @click="reloadTagQuery">重试</button>
        </div>

        <!-- 错误（关键词搜索） -->
        <div v-else-if="errorMessage && effectiveMode !== TAG_SEARCH_TYPE" class="results-error">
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
        <div v-else-if="effectiveMode !== TAG_SEARCH_TYPE && loading && articles.length === 0" class="skeleton-list">
          <div v-for="n in 4" :key="n" class="skeleton-card">
            <div class="skeleton-line skeleton-line--title" />
            <div class="skeleton-line skeleton-line--body" />
            <div class="skeleton-line skeleton-line--body short" />
          </div>
        </div>

        <!-- 骨架屏（标签搜索） -->
        <div v-else-if="effectiveMode === TAG_SEARCH_TYPE && tagLoading && tagArticles.length === 0" class="skeleton-list">
          <div v-for="n in 4" :key="n" class="skeleton-card">
            <div class="skeleton-line skeleton-line--title" />
            <div class="skeleton-line skeleton-line--body" />
            <div class="skeleton-line skeleton-line--body short" />
          </div>
        </div>

        <!-- 空结果（关键词搜索） -->
        <div v-else-if="effectiveMode !== TAG_SEARCH_TYPE && articles.length === 0" class="results-placeholder">
          <div class="placeholder-icon">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
              <circle cx="11" cy="11" r="8" />
              <path d="M21 21l-4.35-4.35" />
            </svg>
          </div>
          <p class="placeholder-text">没有匹配到文章，试试更换关键词</p>
        </div>

        <!-- 空结果（标签搜索） -->
        <div v-else-if="effectiveMode === TAG_SEARCH_TYPE && tagArticles.length === 0" class="results-placeholder">
          <div class="placeholder-icon">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
              <circle cx="11" cy="11" r="8" />
              <path d="M21 21l-4.35-4.35" />
            </svg>
          </div>
          <p class="placeholder-text">该标签下暂无文章，试试其他标签</p>
        </div>

        <!-- 结果列表（关键词搜索） -->
        <div v-else-if="effectiveMode !== TAG_SEARCH_TYPE" class="result-list">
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
import type { SearchTypeOption } from '@/components/search/SearchBox.vue'
import ArticlePreviewCard from '@/components/ArticlePreviewCard.vue'
import type { ArticlePreviewItem } from '@/components/ArticlePreviewCard.vue'
import UserCard from '@/components/UserCard.vue'
import type { UserCardItem } from '@/components/UserCard.vue'
import { useSearchHistory } from '@/composables/useSearchHistory'
import {
  searchArticles,
  searchUsers,
  type ArticleSearchItem,
  type ArticleSearchQueryDTO,
  type ArticleSearchSortBy,
  type SearchEntityType,
  type UserSearchItem,
  type UserSearchQueryDTO,
  type UserSearchType,
} from '@/api/search'
import { filterArticlesByTag, type TagFilterArticleItem, type TagFilterSortBy, type TagFilterQueryDTO } from '@/api/tag'

// ======================== 类型 ========================

type SearchType = SearchEntityType

interface SortOption {
  label: string
  value: ArticleSearchSortBy
}

// ======================== 常量 ========================

const DEFAULT_TYPE: SearchType = 'article'
const DEFAULT_SORT_BY: ArticleSearchSortBy = 'relevance'
const PAGE_LIMIT = 10

const searchTypeOptions: SearchTypeOption[] = [
  { key: 'article', label: '文章', disabled: false },
  { key: 'tag', label: '标签', disabled: false },
  { key: 'user', label: '用户', disabled: false },
]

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

/** 标签搜索模式标记 */
const TAG_SEARCH_TYPE = 'tag' as const
type EffectiveSearchMode = SearchType | typeof TAG_SEARCH_TYPE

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
const { add: addHistory } = useSearchHistory()

const queryKeyword = ref('')
const activeType = ref<SearchType>(DEFAULT_TYPE)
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
  if (effectiveMode.value === TAG_SEARCH_TYPE) return tagArticles.value.length > 0 && !tagNoMore.value
  if (activeType.value === 'user') {
    if (!userHasMoreFromServer.value) return false
    return userLoadedCount.value < userTotal.value
  }
  if (activeType.value !== 'article') return false
  if (!hasMoreFromServer.value) return false
  return loadedCount.value < total.value
})

/** 当前实际搜索模式：如果触发了标签搜索则显示标签模式 */
const effectiveMode = computed<EffectiveSearchMode>(() => {
  if (tagQuery.value) return TAG_SEARCH_TYPE
  return activeType.value
})

// ======================== 工具函数 ========================

function getQueryFirstValue(value: unknown): string {
  if (Array.isArray(value)) return value[0] || ''
  if (typeof value === 'string') return value
  return ''
}

function normalizeType(typeValue: string): SearchType {
  if (typeValue === 'user' || typeValue === 'article') return typeValue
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
  addHistory(keyword)

  if (type === 'tag') {
    // 标签搜索：页内展示，不跳转路由
    queryKeyword.value = ''
    articles.value = []
    resetArticleResultState()
    tagQuery.value = keyword.trim()
    tagSortBy.value = 'createTime'
    tagErrorMessage.value = ''
    fetchTagResults(true)
    return
  }

  if (type === 'user') {
    // 用户搜索：走路由驱动，统一在 watcher 中处理
    tagQuery.value = ''
    tagArticles.value = []
    tagNoMore.value = false
    articles.value = []
    resetArticleResultState()

    router.replace({
      path: '/search',
      query: { keyword, type: 'user' },
    })
    return
  }

  // 关键词搜索
  tagQuery.value = ''
  tagArticles.value = []
  tagNoMore.value = false

  const resolvedType = (type || activeType.value) as SearchType

  router.replace({
    path: '/search',
    query: { keyword, type: resolvedType, sortBy: sortBy.value },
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
    console.error('获取搜索结果失败:', error)
    errorMessage.value = '搜索请求失败，请稍后重试'
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function reloadCurrentQuery() {
  if (activeType.value !== 'article' || !queryKeyword.value) return
  fetchArticleResults(true)
}

function loadMore() {
  if (effectiveMode.value === TAG_SEARCH_TYPE) {
    fetchTagResults(false)
    return
  }
  if (activeType.value === 'user') {
    fetchUserResults(false)
    return
  }
  if (activeType.value !== 'article') return
  fetchArticleResults(false)
}

// ======================== 标签搜索 ========================

function resetTagResultState() {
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
      limit: PAGE_LIMIT,
      offset: isInitialFetch ? 0 : userNextOffset.value,
    }

    const response = await searchUsers(params)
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
    console.error('获取用户搜索结果失败:', error)
    userErrorMessage.value = '搜索请求失败，请稍后重试'
  } finally {
    userLoading.value = false
    userLoadingMore.value = false
  }
}

function reloadUserQuery() {
  if (activeType.value !== 'user' || !queryKeyword.value) return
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
    console.error('标签搜索失败:', err)
    tagErrorMessage.value = '标签搜索失败，请稍后重试'
  } finally {
    tagLoading.value = false
    tagLoadingMore.value = false
  }
}

function reloadTagQuery() {
  if (!tagQuery.value) return
  fetchTagResults(true)
}

// ======================== 路由监听 ========================

watch(
  () => route.query,
  () => {
    const currentKeyword = getQueryFirstValue(route.query.keyword).trim()
    const currentTypeRaw = getQueryFirstValue(route.query.type)
    const currentSortBy = normalizeSortBy(getQueryFirstValue(route.query.sortBy))

    // 标签搜索通过 query type=tag 触发
    if (currentTypeRaw === 'tag' && currentKeyword) {
      resetArticleResultState()
      resetUserResultState()
      queryKeyword.value = ''
      activeType.value = 'article'
      sortBy.value = currentSortBy
      errorMessage.value = ''
      tagQuery.value = currentKeyword
      tagSortBy.value = 'createTime' as TagFilterSortBy
      tagErrorMessage.value = ''
      fetchTagResults(true)
      return
    }

    const currentType = normalizeType(currentTypeRaw)

    // 切换到非标签模式时清空标签数据
    tagQuery.value = ''
    tagArticles.value = []
    tagNoMore.value = false

    // 用户搜索
    if (currentType === 'user') {
      resetArticleResultState()
      queryKeyword.value = currentKeyword
      activeType.value = currentType
      sortBy.value = DEFAULT_SORT_BY
      errorMessage.value = ''
      userErrorMessage.value = ''
      fetchUserResults(true)
      return
    }

    queryKeyword.value = currentKeyword
    activeType.value = currentType
    sortBy.value = currentSortBy
    errorMessage.value = ''

    // 清理用户搜索结果
    users.value = []
    userTotal.value = 0

    if (!currentKeyword || currentType !== 'article') {
      resetArticleResultState()
      return
    }

    fetchArticleResults(true)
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
  background: #f5f5f7;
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
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(40px) saturate(180%);
  -webkit-backdrop-filter: blur(40px) saturate(180%);
  border: 1px solid rgba(0, 0, 0, 0.06);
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
  color: #86868b;
  flex-shrink: 0;
}

.sort-btns {
  display: flex;
  gap: 2px;
  background: rgba(0, 0, 0, 0.04);
  border-radius: 8px;
  padding: 3px;
}

.sort-btn {
  padding: 5px 14px;
  font-size: 12px;
  font-weight: 500;
  color: #6e6e73;
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.18s ease;
  white-space: nowrap;
}

.sort-btn:hover:not(.active) {
  color: #0071e3;
  background: rgba(0, 122, 255, 0.08);
}

.sort-btn.active {
  color: #1d1d1f;
  background: #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08), 0 1px 2px rgba(0, 0, 0, 0.04);
}

/* ---- 分隔线 ---- */
.card-divider {
  margin: 24px 0 20px;
  border: none;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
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
  color: #1d1d1f;
  letter-spacing: -0.022em;
}

.results-count {
  font-size: 14px;
  color: #86868b;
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
  color: #c7c7cc;
}

.placeholder-text {
  margin: 0;
  font-size: 15px;
  color: #86868b;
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
  background: rgba(0, 0, 0, 0.03);
}

.skeleton-line {
  height: 14px;
  border-radius: 7px;
  background: rgba(0, 0, 0, 0.06);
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
  color: #aeaeb2;
}

.load-more-text--end {
  color: #c7c7cc;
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
