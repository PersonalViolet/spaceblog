import { getArticleAuthorId } from '@/api/article/userArticleApi'
import type { MessageVO } from '@/api/user/MessageApi'

/**
 * 消息关联目标类型，与后端 UserMessageTargetTypeConstant 保持一致
 */
export const MESSAGE_TARGET_TYPE = {
  ARTICLE: 'article'
} as const

/**
 * 目标类型 → 跳转路径解析器
 * 返回 null 表示该目标当前无法跳转（调用方不跳转）
 *
 * 新增目标类型时在此登记一条即可，调用方无需改动
 */
const TARGET_PATH_RESOLVERS: Record<string, (targetId: number) => Promise<string | null>> = {
  [MESSAGE_TARGET_TYPE.ARTICLE]: async (targetId) => {
    // 文章详情路由是 /article/{作者userId}/{articleId}，
    // 而消息里只有 articleId，需要先反查文章作者
    const authorId = Number(await getArticleAuthorId(targetId))
    if (!Number.isFinite(authorId) || authorId <= 0) {
      return null
    }

    return `/article/${authorId}/${targetId}`
  }
}

/** 该目标类型是否已登记解析器 */
export function isMessageTargetSupported(targetType?: string | null): boolean {
  if (typeof targetType !== 'string' || !targetType) {
    return false
  }

  // 用 hasOwnProperty 而非 in，避免 "toString" 之类原型链上的键被误判为已登记
  return Object.prototype.hasOwnProperty.call(TARGET_PATH_RESOLVERS, targetType)
}

/**
 * 消息是否可点击跳转
 * 要求 targetType 已登记解析器，且 targetId 为有效正整数
 */
export function isMessageNavigable(message: MessageVO): boolean {
  if (!isMessageTargetSupported(message.targetType)) {
    return false
  }

  const targetId = Number(message.targetId)
  return Number.isFinite(targetId) && Number.isInteger(targetId) && targetId > 0
}

/**
 * 解析消息的跳转路径
 *
 * @returns 可跳转时返回路由路径；消息本身没有可打开的目标时返回 null
 * @throws 目标解析失败（如文章不存在、无权查看）时抛出，由调用方决定如何处理。
 *         这类错误的具体原因已由请求拦截器统一提示，调用方不必重复弹提示
 */
export async function resolveMessageTargetPath(message: MessageVO): Promise<string | null> {
  if (!isMessageNavigable(message)) {
    return null
  }

  const resolver = TARGET_PATH_RESOLVERS[message.targetType as string]
  if (!resolver) {
    return null
  }

  return resolver(Number(message.targetId))
}
