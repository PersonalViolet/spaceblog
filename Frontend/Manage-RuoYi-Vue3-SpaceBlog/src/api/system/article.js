import request from '@/utils/request'

// 查询文章管理列表
export function listArticle(query) {
  return request({
    url: '/system/article/list',
    method: 'get',
    params: query
  })
}

// 查询文章管理详细
export function getArticle(id) {
  return request({
    url: '/system/article/' + id,
    method: 'get'
  })
}

// 查询文章正文内容
export function getArticleContent(id) {
  return request({
    url: '/system/article/content/' + id,
    method: 'get'
  })
}

// 新增文章管理
export function addArticle(data) {
  return request({
    url: '/system/article',
    method: 'post',
    data: data
  })
}

// 修改文章管理
export function updateArticle(data) {
  return request({
    url: '/system/article',
    method: 'put',
    data: data
  })
}

// 删除文章管理
export function delArticle(id) {
  return request({
    url: '/system/article/' + id,
    method: 'delete'
  })
}

export function listComments(articleId, params) {
  return request({ url: `/system/article/${articleId}/comments`, method: 'get', params })
}

export function changeCommentVisibility(articleId, commentId, visible) {
  return request({
    // 防重复提交拦截器只比较 URL 和请求体，需区分隐藏与恢复。
    url: `/system/article/${articleId}/comments/${commentId}/visibility?visible=${visible}`,
    method: 'put'
  })
}
