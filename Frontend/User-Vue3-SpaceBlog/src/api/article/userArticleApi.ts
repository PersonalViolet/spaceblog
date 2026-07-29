import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'
import { type PageResult } from '@/api/PageResult'
export interface ArticleQueryDTO {
  page: number
  pageSize: number
  sortBy?: string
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



