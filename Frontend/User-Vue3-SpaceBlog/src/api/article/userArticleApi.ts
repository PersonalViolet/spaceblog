import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'
import { type PageResult } from '@/api/PageResult'
export interface ArticleQueryDTO {
  page: number
  pageSize: number
  sortBy?: string
}

// ==================== Feed 流类型 ====================

/** Feed 查询参数 */
export interface ArticleFeedQueryDTO {
  feedType?: string     // "latest" | "recommended"，默认 "latest"
  lastPublishedAt?: number | null  // 游标-发布时间戳（latest 模式）
  lastScore?: number | null        // 游标-推荐评分（recommended 模式）
  lastId?: number | null           // 游标-文章 ID（通用）
  limit?: number                   // 每页数量，默认 10
}

/** 文章 Feed 流 VO（包含作者 Profile 信息） */
export interface ArticleFeedVO {
  // 文章字段
  id: number
  title: string
  summary?: string
  publishedAt?: string
  views?: number
  likes?: number
  stars?: number
  coverAssetUrl?: string
  coverAssetId?: number
  isShow?: number
  status?: number
  contentFormat?: string
  version?: number
  remark?: string
  adminCreateBy?: number
  userCreateBy?: number
  createTime?: string
  adminUpdateBy?: number
  userUpdateBy?: number
  updateTime?: string
  // 作者 Profile 信息
  username?: string
  authorAvatarUrl?: string
  authorIntro?: string
  authorArticleCount?: number
  authorStarCount?: number
  authorLikeCount?: number
}

/** Feed 游标分页结果 */
export interface ArticleCursorPageVO<T> {
  lastPublishedAt?: number | null  // 下一页游标（latest 模式）
  lastScore?: number | null        // 下一页游标（recommended 模式）
  lastId?: number | null           // 下一页游标（通用）
  records: T[]
}


export interface Article {
  id: number
  title: string
  summary?: string
  publishedAt?: string
  views?: number
  likes?: number
  stars?: number
  coverAssetUrl?: string
  coverAssetId?: number
  isShow?: number
  status?: number
  contentFormat?: string
  version?: number
  remark?: string
  adminCreateBy?: number
  userCreateBy?: number
  createTime?: string
  adminUpdateBy?: number
  userUpdateBy?: number
  updateTime?: string
  username?: string
}



export interface ArticleBlockVO {
  id: number
  articleId: number
  seq: number
  blockType: string
  text: string | null
  articleAssetId: number | null
  createTime: string
  updateTime: string
  url: string | null
}

export interface TagVO {
  tagId: number
  displayName: string
  slug?: string
}

export interface ArticleDetailVO {
  isOwner: boolean
  tagVOs: TagVO[]
  article: Article
  articleBlockVO: ArticleBlockVO[]
}

// 查询指定用户的公开文章群
export function getUserPublicArticles(userId: number, params: ArticleQueryDTO = {page: 1, pageSize: 5}): Promise<PageResult<Article>> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${userId}`,
    method: 'get',
    params
  })
}

// 查询指定文章详情
export function getArticleDetail(userId: number, articleId: number): Promise<ArticleDetailVO> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${userId}/${articleId}`,
    method: 'get'
  })
}

/**
 * 根据文章ID查询文章作者的用户ID
 * 文章详情路由需要「作者 userId + articleId」，已知 articleId 时用它反查作者
 * 无权查看的文章（如他人的未发布文章）会返回 403
 */
export function getArticleAuthorId(articleId: number): Promise<number> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/author`,
    method: 'get'
  })
}

/**
 * 修改指定文章状态
 */
export function updateArticleStatus(userId: number, articleId: number, status: number): Promise<any> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${userId}/${articleId}/status`,
    method: 'patch', // 使用 PATCH 方法与后端对应
    headers: {
        'Content-Type': 'application/json'
    },
    data: status // 将状态放在请求体中
  })
}

/**
 * 文章浏览量增加
 */
export function incrementArticleViews(articleId: number): Promise<any> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/views`,
    method: 'post', // 使用 POST 方法与后端对应
    headers: {
        'Content-Type': 'application/json'
    },
    data: {} // 空对象，因为后端不需要额外的数据
  })
}

/**
 * 设置文章点赞状态（点赞/取消点赞）
 * @param articleId 文章ID
 * @param isLike true=点赞, false=取消点赞
 * @returns true=已点赞, false=已取消
 */
export function toggleArticleLike(articleId: number, isLike: boolean): Promise<boolean> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/like`,
    method: 'put',
    params: { isLike: isLike },
    headers: {
        'Content-Type': 'application/json'
    },
  })
}

/**
 * 获取用户对文章的点赞状态
 * @returns true=已点赞, false=未点赞
 */
export function getArticleLikeStatus(articleId: number): Promise<boolean> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/like-status`,
    method: 'get',
  })
}

/**
 * 设置文章收藏状态（收藏/取消收藏）
 * @param articleId 文章ID
 * @param isStar true=收藏, false=取消收藏
 * @returns true=已收藏, false=已取消
 */
export function toggleArticleStar(articleId: number, isStar: boolean): Promise<boolean> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/star`,
    method: 'put',
    params: { isStar: isStar },
    headers: {
        'Content-Type': 'application/json'
    },
  })
}

/**
 * 获取用户对文章的收藏状态
 * @returns true=已收藏, false=未收藏
 */
export function getArticleStarStatus(articleId: number): Promise<boolean> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + `/${articleId}/star-status`,
    method: 'get',
  })
}

// ==================== Feed 流 API ====================

/**
 * 获取文章 Feed 流（最新/推荐），使用游标分页
 * @param params 查询参数（feedType、游标、limit）
 * @returns 游标分页结果
 */
export function getArticleFeed(params: ArticleFeedQueryDTO = {}): Promise<ArticleCursorPageVO<ArticleFeedVO>> {
  return request({
    url: ApiPrefixConstant.ARTICLE + VersionConstant.V1 + '/feed',
    method: 'get',
    params
  })
}



