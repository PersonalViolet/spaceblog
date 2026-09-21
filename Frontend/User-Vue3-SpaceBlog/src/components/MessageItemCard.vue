<template>
  <article class="message-card" :class="{ 'is-unread': isUnread }">
    <!-- 未读标记：左侧蓝点 -->
    <span v-if="isUnread" class="unread-dot" aria-hidden="true"></span>

    <div class="message-icon">
      <el-icon><Bell /></el-icon>
    </div>

    <div class="message-body">
      <h3 class="message-title">{{ message.title }}</h3>
      <p class="message-content">{{ message.content }}</p>
      <span class="message-time">{{ formattedTime }}</span>
    </div>

    <div class="message-actions">
      <!-- 未读时可点「确认」标记已读；已读后替换为不可点的标记 -->
      <el-button
        v-if="isUnread"
        class="confirm-btn"
        type="primary"
        plain
        :loading="markingRead"
        @click="handleMarkRead"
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
        @click="handleDelete"
      >
        删除
      </el-button>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Bell, Check } from '@element-plus/icons-vue'
import { MESSAGE_READ_STATUS, type MessageVO } from '@/api/user/MessageApi'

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
}>()

const isUnread = computed(() => Number(props.message.isRead) === MESSAGE_READ_STATUS.UNREAD)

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
</script>

<style scoped>
.message-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 20px 24px;
  border: 1px solid #edf0f4;
  border-radius: 16px;
  background: #ffffff;
  transition: border-color 0.24s ease, box-shadow 0.24s ease, background 0.24s ease;
}

.message-card:hover {
  border-color: #d6e7ff;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.12);
}

/* 未读：浅色底 + 左侧蓝点 */
.message-card.is-unread {
  background: #f5f9ff;
  border-color: #dbe9ff;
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
  color: #1f2937;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.45;
  word-break: break-word;
}

.message-content {
  margin: 8px 0 0;
  color: #6b7280;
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
  color: #4b5563;
}

.message-card:not(.is-unread) .message-content {
  color: #9aa3b0;
}

.message-time {
  display: inline-block;
  margin-top: 8px;
  color: #9aa3b0;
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
  color: #a0a9b8;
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
    border-top: 1px dashed #eef1f5;
  }
}
</style>
