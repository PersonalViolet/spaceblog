import request from '@/utils/request'

// 查询注册码管理列表
export function listRegistrationCode() {
  return request({
    url: '/system/registration_code/list',
    method: 'get'
  })
}

// 新增注册码
export function addRegistrationCode(data) {
  return request({
    url: '/system/registration_code',
    method: 'post',
    data: data
  })
}

// 修改注册码过期时间
export function updateRegistrationCode(data) {
  return request({
    url: '/system/registration_code',
    method: 'put',
    data: data
  })
}

// 删除注册码
export function delRegistrationCode(codes) {
  return request({
    url: '/system/registration_code/' + codes,
    method: 'delete'
  })
}
