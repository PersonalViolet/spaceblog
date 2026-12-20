<template>
  <article class="uc-card" @click="handleClick">
    <div class="uc-body">
      <div class="uc-avatar">
        <img
          v-if="hasAvatar"
          :src="avatarSrc"
          :alt="displayName"
          class="uc-avatar-img"
          @error="onAvatarError"
        />
        <el-icon v-else :size="32"><User /></el-icon>
      </div>
      <div class="uc-info">
        <h3 class="uc-name">{{ displayName }}</h3>
        <p class="uc-id">用户 ID：{{ userId }}</p>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { User } from '@element-plus/icons-vue'
import defaultAvatar from '@/assets/icons/defaultAvatar.svg'

export interface UserCardItem {
  userId: number
  username: string
  avatarUrl: string | null
}

const props = defineProps<{
  user: UserCardItem
}>()

const emit = defineEmits<{
  click: [user: UserCardItem, event: MouseEvent]
}>()

const avatarError = ref(false)

const userId = computed(() => props.user.userId)
const displayName = computed(() => props.user.username?.trim() || `用户 ${props.user.userId}`)
const avatarSrc = computed(() => {
  if (avatarError.value) return ''
  return props.user.avatarUrl?.trim() || defaultAvatar
})
const hasAvatar = computed(() => !!avatarSrc.value)

function onAvatarError() {
  avatarError.value = true
}

function handleClick(event: MouseEvent) {
  emit('click', props.user, event)
}
</script>

<style scoped>
.uc-card {
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  padding: 16px 20px;
  background: var(--el-bg-color);
  transition: all 0.24s ease;
  cursor: pointer;
  margin-bottom: 12px;
}

.uc-card:hover {
  border-color: var(--el-color-primary-light-7);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.14);
}

.uc-body {
  display: flex;
  align-items: center;
  gap: 16px;
}

.uc-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--el-fill-color);
  flex-shrink: 0;
  color: var(--el-text-color-secondary);
}

.uc-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.uc-info {
  min-width: 0;
}

.uc-name {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.uc-id {
  margin: 0;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .uc-card {
    padding: 14px 16px;
  }

  .uc-avatar {
    width: 48px;
    height: 48px;
  }

  .uc-name {
    font-size: 15px;
  }
}
</style>
