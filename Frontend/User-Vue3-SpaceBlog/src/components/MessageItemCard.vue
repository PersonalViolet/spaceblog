<template>
  <article
    class="message-card"
    :class="{ 'is-unread': isUnread, 'is-navigable': navigable }"
    @click="handleCardClick"
  >
    <!-- 未读标记：左侧蓝点 -->
    <span v-if="isUnread" class="unread-dot" aria-hidden="true"></span>

    <div class="message-icon">
      <el-icon><Bell /></el-icon>
    </div>

    <div class="message-body">
      <h3 class="message-title">
        {{ message.title }}
        <!-- 可跳转时给一个明确的视觉暗示 -->
        <el-icon v-if="navigable" class="navigable-hint"><TopRight /></el-icon>
      </h3>
      <p class="message-content">{{ message.content }}</p>
      <span class="message-time">{{ formattedTime }}</span>
    </div>

    <div class="message-actions">
      <!-- 未读时可点「确认」标记已读；已读后替换为不可点的标记 -->
      <!-- 按钮上的点击要阻止冒泡，否则会同时触发整卡的跳转 -->
      <el-button
        v-if="isUnread"
        class="confirm-btn"
        type="primary"
        plain
        :loading="markingRead"
        @click.stop="handleMarkRead"
      >
        确认
      </el-button>
      <span v-else class="read-badge">
        <el-icon><Check /></el-icon>
        已读
      </span>

      <el-button
        class="delete-btn"
        text
        type="danger"
        :loading="deleting"
        @click.stop="handleDelete"
      >
        删除
      </el-button>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Bell, Check, TopRight } from '@element-plus/icons-vue'
import { MESSAGE_READ_STATUS, type MessageVO } from '@/api/user/MessageApi'
import { isMessageNavigable } from '@/utils/messageTarget'

const props = defineProps<{
  message: MessageVO
  /** 该条消息正在标记已读 */
  markingRead?: boolean
  /** 该条消息正在删除 */
  deleting?: boolean
}>()

const emit = defineEmits<{
  (e: 'mark-read', message: MessageVO): void
  (e: 'delete', message: MessageVO): void
  /** 点击卡片打开消息关联的目标内容（仅当目标可跳转时触发） */
  (e: 'open', message: MessageVO, event: MouseEvent): void
}>()

const isUnread = computed(() => Number(props.message.isRead) === MESSAGE_READ_STATUS.UNREAD)

/** 消息关联的目标是否可跳转，决定整卡是否可点击 */
const navigable = computed(() => isMessageNavigable(props.message))

const formattedTime = computed(() => formatMessageTime(props.message.createTime))

/**
 * 格式化消息时间
 * 近期消息用相对时间，更早的按「今天 / 今年 / 跨年」逐级补全日期
 */
function formatMessageTime(timestamp: number): string {
  if (typeof timestamp !== 'number' || !Number.isFinite(timestamp) || timestamp <= 0) {
    return '未知时间'
  }

  const date = new Date(timestamp)
  if (Number.isNaN(date.getTime())) {
    return '未知时间'
  }

  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const MINUTE = 60 * 1000
  const HOUR = 60 * MINUTE

  if (diff >= 0 && diff < MINUTE) {
    return '刚刚'
  }
  if (diff >= 0 && diff < HOUR) {
    return `${Math.floor(diff / MINUTE)} 分钟前`
  }

  const hh = String(date.getHours()).padStart(2, '0')
  const mm = String(date.getMinutes()).padStart(2, '0')
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  if (date.toDateString() === now.toDateString()) {
    return `今天 ${hh}:${mm}`
  }
  if (date.getFullYear() === now.getFullYear()) {
    return `${month}-${day} ${hh}:${mm}`
  }

  return `${date.getFullYear()}-${month}-${day} ${hh}:${mm}`
}

function handleMarkRead() {
  emit('mark-read', props.message)
}

function handleDelete() {
  emit('delete', props.message)
}

function handleCardClick(event: MouseEvent) {
  if (!navigable.value) {
    return
  }

  emit('open', props.message, event)
}
</script>

<style scoped>
.message-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 20px 24px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 16px;
  background: var(--el-bg-color);
  transition: border-color 0.24s ease, box-shadow 0.24s ease, background 0.24s ease;
}

/* 只有目标可跳转的卡片才表现为可点击 */
.message-card.is-navigable {
  cursor: pointer;
}

.message-card:hover {
  border-color: var(--el-color-primary-light-7);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.12);
}

.message-card.is-navigable:active {
  transform: translateY(1px);
}

/* 未读：浅色底 + 左侧蓝点 */
.message-card.is-unread {
  background: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary-light-7);
}

.unread-dot {
  position: absolute;
  left: 10px;
  top: 50%;
  transform: translateY(-50%);
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #409eff;
}

.message-icon {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #a9c8f5, #8fb6ee);
  color: #ffffff;
}

.message-icon .el-icon {
  font-size: 30px;
}

.message-body {
  flex: 1;
  min-width: 0;
}

.message-title {
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 17px;
  font-weight: 700;
  line-height: 1.45;
  word-break: break-word;
}

/* 标题后的跳转提示图标，hover 时稍微移动，暗示可以点进去 */
.navigable-hint {
  margin-left: 4px;
  vertical-align: -2px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
  transition: transform 0.2s ease, color 0.2s ease;
}

.message-card.is-navigable:hover .navigable-hint {
  color: #409eff;
  transform: translate(2px, -2px);
}

.message-content {
  margin: 8px 0 0;
  color: var(--el-text-color-regular);
  font-size: 14px;
  line-height: 1.65;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  word-break: break-word;
}

/* 已读消息整体降低对比度 */
.message-card:not(.is-unread) .message-title {
  font-weight: 600;
  color: var(--el-text-color-regular);
}

.message-card:not(.is-unread) .message-content {
  color: var(--el-text-color-secondary);
}

.message-time {
  display: inline-block;
  margin-top: 8px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.message-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.confirm-btn {
  min-width: 74px;
  border-radius: 10px;
}

.read-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-width: 74px;
  justify-content: center;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.delete-btn {
  border-radius: 10px;
}

@media (max-width: 768px) {
  .message-card {
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 12px;
    padding: 16px;
  }

  .message-icon {
    width: 48px;
    height: 48px;
  }

  .message-icon .el-icon {
    font-size: 22px;
  }

  .message-title {
    font-size: 16px;
  }

  .message-actions {
    width: 100%;
    justify-content: flex-end;
    padding-top: 4px;
    border-top: 1px dashed var(--el-border-color-light);
  }
}
</style>
