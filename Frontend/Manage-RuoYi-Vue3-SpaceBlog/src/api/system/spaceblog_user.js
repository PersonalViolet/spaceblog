import request from '@/utils/request'

// 查询用户管理列表
export function listSpaceblog_user(query) {
  return request({
    url: '/system/spaceblog_user/list',
    method: 'get',
    params: query
  })
}

// 查询用户管理详细
export function getSpaceblog_user(id) {
  return request({
    url: '/system/spaceblog_user/' + id,
    method: 'get'
  })
}

// 新增用户管理
export function addSpaceblog_user(data) {
  return request({
    url: '/system/spaceblog_user',
    method: 'post',
    data: data
  })
}

// 修改用户管理
export function updateSpaceblog_user(data) {
  return request({
    url: '/system/spaceblog_user',
    method: 'put',
    data: data
  })
}

// 删除用户管理
export function delSpaceblog_user(id) {
  return request({
    url: '/system/spaceblog_user/' + id,
    method: 'delete'
  })
}
