<script setup lang="ts">
import { computed, nextTick } from 'vue'
import { useColorMode } from '@vueuse/core'
import { Moon, Sunny } from '@element-plus/icons-vue'

const mode = useColorMode({ storageKey: 'spaceblog-theme' })
const isDark = computed(() => mode.value === 'dark')
const label = computed(() => isDark.value ? '切换到浅色模式' : '切换到深色模式')

function switchMode() {
  mode.value = isDark.value ? 'light' : 'dark'
  return nextTick()
}

async function toggleTheme(event: MouseEvent) {
  if (!document.startViewTransition || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return switchMode()
  }

  const root = document.documentElement
  if (root.classList.contains('theme-changing')) return

  // 键盘触发时从按钮中心展开
  const rect = (event.currentTarget as HTMLElement).getBoundingClientRect()
  const x = event.detail ? event.clientX : rect.left + rect.width / 2
  const y = event.detail ? event.clientY : rect.top + rect.height / 2
  const radius = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y))
  root.style.setProperty('--theme-origin', `${x}px ${y}px`)
  root.style.setProperty('--theme-radius', `${Math.ceil(radius)}px`)
  root.classList.add('theme-changing')
  try {
    await document.startViewTransition(switchMode).finished
  } finally {
    root.classList.remove('theme-changing')
    root.style.removeProperty('--theme-origin')
    root.style.removeProperty('--theme-radius')
  }
}
</script>

<template>
  <button
    type="button"
    class="theme-toggle"
    :title="label"
    :aria-label="label"
    @click="toggleTheme"
  >
    <el-icon :key="mode" :size="21" aria-hidden="true">
      <Sunny v-if="isDark" />
      <Moon v-else />
    </el-icon>
  </button>
</template>

<style scoped>
.theme-toggle {
  display: grid;
  place-items: center;
  flex: none;
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: var(--el-text-color-regular);
  cursor: pointer;
}

.theme-toggle:hover,
.theme-toggle:focus-visible {
  background: var(--el-fill-color);
  color: var(--el-color-primary);
}
</style>

<style>
@property --theme-reveal {
  syntax: '<length>';
  inherits: false;
  initial-value: 0px;
}

html.theme-changing::view-transition-old(root),
html.theme-changing::view-transition-new(root) {
  animation: none;
  mix-blend-mode: normal;
}

html.theme-changing::view-transition-new(root) {
  mask-image: radial-gradient(
    circle at var(--theme-origin),
    black var(--theme-reveal),
    transparent calc(var(--theme-reveal) + 100px)
  );
  animation: theme-reveal 520ms cubic-bezier(0.3, 0, 0.25, 1) both;
}

@keyframes theme-reveal {
  from { --theme-reveal: -100px; }
  to { --theme-reveal: var(--theme-radius); }
}

.theme-changing .theme-toggle .el-icon {
  animation: theme-icon-in 400ms ease-out both;
}

@keyframes theme-icon-in {
  from { transform: rotate(-90deg) scale(0.5); opacity: 0; }
  to { transform: rotate(0) scale(1); opacity: 1; }
}
</style>
