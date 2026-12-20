import request from '@/utils/request'
import { ApiPrefixConstant } from '@/api/Constant'

const V2 = '/v2'
const BASE = ApiPrefixConstant.ARTICLE + V2

// ==================== 类型定义 ====================

/** 文章 Markdown 草稿 DTO */
export interface ArticleMarkdownDraftDTO {
  title: string
  contentMd: string
  summary?: string
  remark?: string
  isPublished?: boolean
  tags?: string[]
}

/** 编辑器图片上传响应 */
export interface EditorImageUploadResult {
  url: string
  markdown: string
}

/** Markdown 文章详情 */
export interface ArticleMarkdownDetailVO {
  isOwner: boolean
  tagVOs: TagVO[]
  contentMd: string
  article: Article
}

export interface Article {
  id: number
  title: string
  summary: string
  coverAssetId: number | null
  coverAssetUrl: string | null
  likes: number
  stars: number
  views: number
  isShow: number
  status: number
  contentFormat: string
  version: number
  publishedAt: string | null
  createTime: string
  updateTime: string
}

export interface TagVO {
  id: number
  displayName: string
  slug: string
}

// ==================== API 函数 ====================

/**
 * 编辑器内上传图片（v2）
 * POST /api/article/v2/upload-image
 */
export async function uploadEditorImage(file: File): Promise<EditorImageUploadResult> {
  const formData = new FormData()
  formData.append('image', file)
  // request 拦截器已解包 res.data，此处 res 即 EditorImageUploadResult
  return request.post(`${BASE}/upload-image`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

/**
 * 保存 / 发布 Markdown 格式的文章（v2）
 * POST /api/article/v2/draft
 */
export async function saveMarkdownArticle(
  dto: ArticleMarkdownDraftDTO,
  coverImage?: File
): Promise<void> {
  const formData = new FormData()
  formData.append('articleMarkdownDraftDTOJSON', JSON.stringify(dto))
  if (coverImage) {
    formData.append('coverImage', coverImage)
  }
  await request.post(`${BASE}/draft`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

/**
 * 获取 Markdown 格式的文章详情（v2）
 * GET /api/article/v2/{userId}/{articleId}
 */
export async function getMarkdownArticleDetail(
  userId: number,
  articleId: number
): Promise<ArticleMarkdownDetailVO> {
  return request.get(`${BASE}/${userId}/${articleId}`)
}

/**
 * 更新 Markdown 格式的文章（v2 编辑接口）
 * PUT /api/article/v2/{userId}/{articleId}
 */
export async function updateMarkdownArticle(
  userId: number,
  articleId: number,
  dto: ArticleMarkdownDraftDTO,
  coverImage?: File
): Promise<void> {
  const formData = new FormData()
  formData.append('articleMarkdownDraftDTOJSON', JSON.stringify(dto))
  if (coverImage) {
    formData.append('coverImage', coverImage)
  }
  await request.put(`${BASE}/${userId}/${articleId}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export async function deleteArticle(articleId: number): Promise<void> {
  await request.delete(`${BASE}/${articleId}`)
}
