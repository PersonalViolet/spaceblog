import request from "@/utils/request";
import { ApiPrefixConstant, VersionConstant } from "@/api/Constant";

/**
 * 检查当前用户认证状态
 * 浏览器自动携带 HttpOnly Cookie，后端验证后返回结果
 * 若需获取用户详细信息，请从 localStorage 中读取（登录时已存储）
 * @returns 若已登录 resolve，未登录则 Promise reject
 */
export function checkAuth(): Promise<void> {
  return request({
    url: ApiPrefixConstant.AUTH + VersionConstant.V1 + '/check',
    method: 'get'
  });
}
