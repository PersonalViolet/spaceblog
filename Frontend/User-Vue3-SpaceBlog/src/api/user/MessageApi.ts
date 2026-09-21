import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'

/** 消息类型，与后端 UserMessageTypeConstant 保持一致 */
export const MESSAGE_TYPES = ['normal', 'reply'] as const

export type MessageType = (typeof MESSAGE_TYPES)[number]

/** 消息类型的中文文案 */
export const MESSAGE_TYPE_LABELS: Record<MessageType, string> = {
  normal: '普通消息',
  reply: '回复消息'
}

/** 消息已读状态，与后端 UserMessageReadStatusConstant 保持一致 */
export const MESSAGE_READ_STATUS = {
  UNREAD: 0,
  READ: 1
} as const

export interface MessageVO {
  id: number
  /** 发送者用户 ID，-1 表示系统消息 */
  senderId: number
  /** 0 未读，1 已读 */
  isRead: number
  messageType: string
  targetType: string | null
  targetId: number | null
  title: string
  content: string
  /** JSON 字符串，按 messageType 自行解析 */
  extra: string | null
  /** 创建时间（毫秒时间戳） */
  createTime: number
}

export interface MessageCursorPageVO {
  /** 下一页游标：本页最后一条的创建时间，本页无记录时为 null */
  lastCreateTime: number | null
  /** 下一页游标：本页最后一条的主键，本页无记录时为 null */
  lastId: number | null
  records: MessageVO[]
}

export interface MessageQueryDTO {
  /** 不传表示查询全部消息类型 */
  messageType?: MessageType | null
  /** 与 lastId 必须成对传递 */
  lastCreateTime?: number
  /** 与 lastCreateTime 必须成对传递 */
  lastId?: number
  /** 返回记录数，默认 10，最大 50 */
  limit?: number
}

export interface UnreadCountVO {
  total: number
  /** key 为消息类型，value 为未读条数 */
  counts: Record<string, number>
}

const DEFAULT_LIMIT = 10
const MAX_LIMIT = 50

function normalizeLimit(limit?: number): number {
  if (typeof limit !== 'number' || !Number.isFinite(limit) || limit <= 0) {
    return DEFAULT_LIMIT
  }

  return Math.min(Math.floor(limit), MAX_LIMIT)
}

/**
 * 校验并拼接游标参数
 * 后端要求 lastCreateTime 与 lastId 必须成对出现，只传一个会返回 400，
 * 这里提前拦住，避免发出必然失败的请求
 */
function appendCursorPair(query: URLSearchParams, params: MessageQueryDTO) {
  const hasLastId = params.lastId !== undefined && params.lastId !== null
  const hasLastCreateTime = params.lastCreateTime !== undefined && params.lastCreateTime !== null

  if (hasLastId !== hasLastCreateTime) {
    throw new Error('lastCreateTime 与 lastId 必须成对传递')
  }

  if (hasLastId && hasLastCreateTime) {
    query.append('lastCreateTime', String(params.lastCreateTime))
    query.append('lastId', String(params.lastId))
  }
}

function buildMessageQuery(params: MessageQueryDTO): string {
  const query = new URLSearchParams()

  if (params.messageType) {
    if (!MESSAGE_TYPES.includes(params.messageType)) {
      throw new Error('不支持的消息类型')
    }
    query.append('messageType', params.messageType)
  }

  query.append('limit', String(normalizeLimit(params.limit)))
  appendCursorPair(query, params)

  return query.toString()
}

/**
 * 3.3.4 获取用户自己的消息列表（按创建时间倒序的游标分页）
 * @param userId 用户ID，必须与当前登录用户一致
 * @param params 查询参数，不传 messageType 表示全部消息类型
 */
export function getUserMessages(
  userId: number,
  params: MessageQueryDTO = {}
): Promise<MessageCursorPageVO> {
  return request({
    url: `${ApiPrefixConstant.USER}${VersionConstant.V1}/messages/${userId}?${buildMessageQuery(params)}`,
    method: 'get'
  })
}

/**
 * 3.3.5 批量将消息置为已读
 * @returns 本次实际被置为已读的消息条数
 */
export function markMessagesAsRead(userId: number, messageIds: number[]): Promise<number> {
  return request({
    url: `${ApiPrefixConstant.USER}${VersionConstant.V1}/messages/${userId}/read`,
    method: 'patch',
    data: { messageIds },
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

/**
 * 3.3.6 获取未读消息数量
 * @param messageType 不传则统计全部消息类型
 */
export function getUnreadMessageCount(
  userId: number,
  messageType?: MessageType | null
): Promise<UnreadCountVO> {
  const query = new URLSearchParams()
  if (messageType) {
    query.append('messageType', messageType)
  }

  const queryString = query.toString()

  return request({
    url: `${ApiPrefixConstant.USER}${VersionConstant.V1}/messages/${userId}/unread-count${
      queryString ? `?${queryString}` : ''
    }`,
    method: 'get'
  })
}

/** 3.3.7 删除用户指定的消息 */
export function deleteUserMessage(userId: number, messageId: number): Promise<null> {
  return request({
    url: `${ApiPrefixConstant.USER}${VersionConstant.V1}/messages/${userId}?messageId=${messageId}`,
    method: 'delete'
  })
}
