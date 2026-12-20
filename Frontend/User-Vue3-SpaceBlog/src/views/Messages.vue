<template>
  <div class="messages-page">
    <div class="messages-shell">
      <header class="messages-header">
        <h1 class="messages-title">最近收到的消息</h1>

        <el-select
          v-model="activeType"
          class="type-select"
          :disabled="userId === null"
          @change="handleTypeChange"
        >
          <el-option label="全部消息" value="all">
            <div class="type-option">
              <span>全部消息</span>
              <span class="type-count" :class="{ 'has-unread': totalUnread > 0 }">{{ totalUnread }}</span>
            </div>
          </el-option>
          <el-option
            v-for="type in MESSAGE_TYPES"
            :key="type"
            :label="MESSAGE_TYPE_LABELS[type]"
            :value="type"
          >
            <div class="type-option">
              <span>{{ MESSAGE_TYPE_LABELS[type] }}</span>
              <span class="type-count" :class="{ 'has-unread': unreadOf(type) > 0 }">{{ unreadOf(type) }}</span>
            </div>
          </el-option>
        </el-select>
      </header>

      <div class="messages-divider"></div>

      <el-alert
        v-if="errorMessage"
        :title="errorMessage"
        type="error"
        :closable="false"
        show-icon
        class="messages-alert"
      >
        <template #default>
          <el-button type="danger" text @click="loadFirstPage">点击重试</el-button>
        </template>
      </el-alert>

      <el-empty v-else-if="userId === null" description="请先登录后查看消息" />

      <div v-else-if="loading && messages.length === 0" class="skeleton-list">
        <el-skeleton v-for="item in 3" :key="item" animated>
          <template #template>
            <el-skeleton-item variant="rect" style="height: 108px; border-radius: 16px" />
          </template>
        </el-skeleton>
      </div>

      <el-empty v-else-if="messages.length === 0" :description="emptyDescription" />

      <div v-else class="message-list">
        <MessageItemCard
          v-for="message in messages"
          :key="message.id"
          :message="message"
          :marking-read="pendingReadIds.has(message.id)"
          :deleting="pendingDeleteIds.has(message.id)"
          @mark-read="handleMarkRead"
          @delete="handleDelete"
          @open="handleOpen"
        />

        <div ref="loadMoreTriggerRef" class="load-more-trigger">
          <el-icon v-if="loadingMore" class="is-loading"><Loading /></el-icon>
          <span v-if="loadingMore">正在加载更多...</span>
          <span v-else-if="!hasMore">已加载全部消息</span>
          <span v-else>继续下滑加载更多</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useIntersectionObserver } from '@vueuse/core'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import MessageItemCard from '@/components/MessageItemCard.vue'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import { resolveMessageTargetPath } from '@/utils/messageTarget'
import { useUserStore } from '@/stores/user'
import {
  MESSAGE_READ_STATUS,
  MESSAGE_TYPE_LABELS,
  MESSAGE_TYPES,
  deleteUserMessage,
  getUnreadMessageCount,
  getUserMessages,
  markMessagesAsRead,
  type MessageType,
  type MessageVO,
  type UnreadCountVO
} from '@/api/user/MessageApi'

/** 下拉框取值：全部消息或某一个具体消息类型 */
type MessageFilterType = 'all' | MessageType

const PAGE_LIMIT = 10

const userStore = useUserStore()
const { navigate } = useSmartNavigate()

const activeType = ref<MessageFilterType>('all')
const messages = ref<MessageVO[]>([])
const loading = ref(false)
const loadingMore = ref(false)
const errorMessage = ref('')
const unreadCounts = ref<UnreadCountVO | null>(null)

// 正在请求中的消息 ID，用于按钮 loading，同时避免重复点击
const pendingReadIds = reactive(new Set<number>())
const pendingDeleteIds = reactive(new Set<number>())

// 下一页游标，与后端 lastCreateTime / lastId 一一对应
const nextCreateTime = ref<number | null>(null)
const nextId = ref<number | null>(null)
const noMoreFromServer = ref(false)

const loadMoreTriggerRef = ref<HTMLElement | null>(null)

const userId = computed(() => {
  const id = Number(userStore.userInfo?.id)
  return Number.isFinite(id) && id > 0 ? id : null
})

const totalUnread = computed(() => toCount(unreadCounts.value?.total))

const hasMore = computed(() => !noMoreFromServer.value && messages.value.length > 0)

const emptyDescription = computed(() => {
  if (activeType.value === 'all') {
    return '暂无消息'
  }

  return `暂无${MESSAGE_TYPE_LABELS[activeType.value]}`
})

function toCount(value: unknown): number {
  const count = Number(value)
  return Number.isFinite(count) && count > 0 ? count : 0
}

function toNullableNumber(value: unknown): number | null {
  if (value === null || value === undefined) {
    return null
  }

  const parsed = Number(value)
  return Number.isFinite(parsed) ? parsed : null
}

/** 取某个消息类型的未读数，缺失时按 0 处理 */
function unreadOf(type: MessageType): number {
  return toCount(unreadCounts.value?.counts?.[type])
}

/** 本地调整未读数，避免每次标记/删除都重新请求统计接口 */
function adjustUnreadCount(messageType: string, delta: number) {
  const snapshot = unreadCounts.value
  if (!snapshot) {
    return
  }

  const counts = { ...snapshot.counts }
  counts[messageType] = Math.max(0, toCount(counts[messageType]) + delta)

  unreadCounts.value = {
    total: Math.max(0, toCount(snapshot.total) + delta),
    counts
  }
}

function resetListState() {
  messages.value = []
  nextCreateTime.value = null
  nextId.value = null
  noMoreFromServer.value = false
}

/** 首页不传游标，翻页时把上一次响应里的游标原样回传 */
function buildCursorParams() {
  if (nextCreateTime.value === null || nextId.value === null) {
    return {}
  }

  return {
    lastCreateTime: nextCreateTime.value,
    lastId: nextId.value
  }
}

async function fetchUnreadCount() {
  const id = userId.value
  if (id === null) {
    return
  }

  try {
    unreadCounts.value = await getUnreadMessageCount(id)
  } catch (error) {
    // 未读数失败不影响列表展示，仅记录日志
    console.error('获取未读消息数量失败:', error)
  }
}

async function fetchMessages(isInitialFetch: boolean) {
  const id = userId.value
  if (id === null) {
    return
  }

  if (isInitialFetch) {
    loading.value = true
    errorMessage.value = ''
    resetListState()
  } else {
    if (!hasMore.value || loading.value || loadingMore.value) {
      return
    }

    loadingMore.value = true
  }

  try {
    const response = await getUserMessages(id, {
      messageType: activeType.value === 'all' ? null : activeType.value,
      limit: PAGE_LIMIT,
      ...(isInitialFetch ? {} : buildCursorParams())
    })

    const incoming = response.records ?? []
    nextCreateTime.value = toNullableNumber(response.lastCreateTime)
    nextId.value = toNullableNumber(response.lastId)

    if (incoming.length === 0) {
      noMoreFromServer.value = true
      return
    }

    const existingIds = new Set(messages.value.map((item) => item.id))
    const deduplicated = incoming.filter((item) => !existingIds.has(item.id))

    messages.value = isInitialFetch ? deduplicated : [...messages.value, ...deduplicated]

    if (!isInitialFetch && deduplicated.length === 0) {
      noMoreFromServer.value = true
      return
    }

    if (incoming.length < PAGE_LIMIT || nextId.value === null) {
      noMoreFromServer.value = true
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
    errorMessage.value = error instanceof Error ? error.message : '获取消息列表失败，请稍后重试'
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function loadFirstPage() {
  fetchMessages(true)
}

function loadMore() {
  fetchMessages(false)
}

function handleTypeChange() {
  fetchMessages(true)
}

async function handleMarkRead(message: MessageVO) {
  const id = userId.value
  if (id === null || pendingReadIds.has(message.id)) {
    return
  }

  pendingReadIds.add(message.id)

  try {
    // 后端返回实际被更新的条数，已读的消息不会被重复更新（返回 0）
    const updated = await markMessagesAsRead(id, [message.id])
    if (toCount(updated) === 0) {
      return
    }

    // 同步本地状态，无需重新拉取列表和未读数
    const target = messages.value.find((item) => item.id === message.id)
    if (target) {
      target.isRead = MESSAGE_READ_STATUS.READ
    }
    adjustUnreadCount(message.messageType, -1)
  } catch (error) {
    console.error('标记消息已读失败:', error)
  } finally {
    pendingReadIds.delete(message.id)
  }
}

/**
 * 点击消息卡片：跳转到消息关联的目标内容
 * 点进去即视为看过，未读消息顺带标记已读（不阻塞跳转）
 */
async function handleOpen(message: MessageVO, event: MouseEvent) {
  if (Number(message.isRead) === MESSAGE_READ_STATUS.UNREAD) {
    handleMarkRead(message)
  }

  let path: string | null = null
  try {
    path = await resolveMessageTargetPath(message)
  } catch {
    // 文章不存在、无权查看等原因已由请求拦截器提示，这里不再重复弹提示
    return
  }

  if (!path) {
    // 卡片只有在目标可跳转时才会派发 open，正常不会走到这里
    ElMessage.warning('该消息关联的内容暂时无法打开')
    return
  }

  navigate(path, event)
}

async function handleDelete(message: MessageVO) {
  const id = userId.value
  if (id === null || pendingDeleteIds.has(message.id)) {
    return
  }

  try {
    await ElMessageBox.confirm('删除后无法恢复，确定要删除这条消息吗？', '删除消息', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    // 用户取消
    return
  }

  pendingDeleteIds.add(message.id)

  try {
    await deleteUserMessage(id, message.id)

    messages.value = messages.value.filter((item) => item.id !== message.id)

    // 未读消息被删除后，未读数需要同步减一
    if (Number(message.isRead) === MESSAGE_READ_STATUS.UNREAD) {
      adjustUnreadCount(message.messageType, -1)
    }

    ElMessage.success('消息已删除')
  } catch (error) {
    console.error('删除消息失败:', error)
  } finally {
    pendingDeleteIds.delete(message.id)
  }
}

watch(
  userId,
  (id) => {
    if (id === null) {
      return
    }

    fetchUnreadCount()
    fetchMessages(true)
  },
  { immediate: true }
)

useIntersectionObserver(
  loadMoreTriggerRef,
  ([entry]) => {
    if (entry?.isIntersecting) {
      loadMore()
    }
  },
  {
    threshold: 0.1
  }
)
</script>

<style scoped>
.messages-page {
  min-height: calc(100vh - 64px);
  padding: 28px 20px 36px;
}

.messages-shell {
  max-width: 980px;
  margin: 0 auto;
}

.messages-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.messages-title {
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 28px;
  font-weight: 800;
  letter-spacing: 0.01em;
}

/* 去掉下拉框的默认边框，做成参考图里的「文字 + 箭头」样式 */
.type-select {
  width: 190px;
}

.type-select :deep(.el-select__wrapper) {
  background: transparent;
  box-shadow: none;
  font-size: 16px;
  color: var(--el-text-color-regular);
  padding: 4px 8px;
}

.type-select :deep(.el-select__wrapper:hover) {
  background: var(--el-color-primary-light-9);
  border-radius: 10px;
}

.type-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 28px;
}

.type-count {
  min-width: 22px;
  height: 20px;
  padding: 0 7px;
  border-radius: 10px;
  background: var(--el-fill-color);
  color: var(--el-text-color-secondary);
  font-size: 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.type-count.has-unread {
  background: #f56c6c;
  color: #ffffff;
}

.messages-divider {
  margin: 18px 0 22px;
  height: 1px;
  background: var(--el-fill-color);
}

.messages-alert {
  margin-bottom: 16px;
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.load-more-trigger {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

@media (max-width: 768px) {
  .messages-page {
    padding: 16px;
  }

  .messages-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .messages-title {
    font-size: 22px;
  }

  .type-select {
    width: 100%;
  }
}
</style>
