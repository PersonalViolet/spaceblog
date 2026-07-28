import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'

export type SearchEntityType = 'article' | 'user' | 'comment'

export type ArticleSearchSortBy = 'relevance' | 'createTime' | 'views' | 'likes'

export type UserSearchType = 'id' | 'username'

export interface ArticleSearchQueryDTO {
  keyword: string
  sortBy?: ArticleSearchSortBy
  limit?: number
  offset?: number
}

export interface ArticleSearchItem {
  id: number
  title: string
  summary: string
  coverAssetId: number | null
  coverAssetUrl: string | null
  likes: number
  stars: number
  views: number
  authorId: number
  author: string
  createTime: string
  publishedAt: string
  highlightTitle: string | null
  highlightSummary: string | null
}

export interface ArticleSearchResult {
  total: number
  records: ArticleSearchItem[]
  offset?: number
  hasMore?: boolean
}

// ======================== 用户搜索 ========================

export interface UserSearchQueryDTO {
  keyword: string
  searchType?: UserSearchType
  limit?: number
  offset?: number
}

export interface UserSearchItem {
  userId: number
  username: string
  avatarUrl: string | null
}

export interface UserSearchResult {
  total: number
  records: UserSearchItem[]
  offset?: number
  hasMore?: boolean
}

// ======================== 查询构建 ========================

function buildArticleSearchQuery(params: ArticleSearchQueryDTO): string {
  const query = new URLSearchParams()

  query.append('keyword', params.keyword)

  if (params.sortBy) {
    query.append('sortBy', params.sortBy)
  }

  if (params.limit) {
    query.append('limit', String(params.limit))
  }

  if (params.offset != null) {
    query.append('offset', String(params.offset))
  }

  return query.toString()
}

function buildUserSearchQuery(params: UserSearchQueryDTO): string {
  const query = new URLSearchParams()

  query.append('keyword', params.keyword)

  if (params.searchType) {
    query.append('searchType', params.searchType)
  }

  if (params.limit) {
    query.append('limit', String(params.limit))
  }

  if (params.offset != null) {
    query.append('offset', String(params.offset))
  }

  return query.toString()
}

// ======================== API 函数 ========================

export function searchArticles(params: ArticleSearchQueryDTO): Promise<ArticleSearchResult> {
  const queryString = buildArticleSearchQuery(params)

  return request({
    url: `${ApiPrefixConstant.SEARCH}${VersionConstant.V1}/article?${queryString}`,
    method: 'get'
  })
}

export function searchUsers(params: UserSearchQueryDTO): Promise<UserSearchResult> {
  const queryString = buildUserSearchQuery(params)

  return request({
    url: `${ApiPrefixConstant.SEARCH}${VersionConstant.V1}/user?${queryString}`,
    method: 'get'
  })
}
