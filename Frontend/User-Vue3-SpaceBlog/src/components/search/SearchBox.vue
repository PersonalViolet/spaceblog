<template>
  <div
    ref="rootRef"
    class="searchbox"
    :class="[`searchbox--${mode}`]"
  >
    <div class="searchbox-input-wrap">
      <!-- 搜索图标（可点击触发搜索） -->
      <svg
        class="searchbox-icon"
        :class="{ 'searchbox-icon--focus': isFocused }"
        width="18"
        height="18"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2"
        stroke-linecap="round"
        @click="onSubmit"
      >
        <circle cx="11" cy="11" r="8" />
        <path d="M21 21l-4.35-4.35" />
      </svg>

      <input
        ref="inputRef"
        v-model="keyword"
        class="searchbox-input"
        :class="{ 'searchbox-input--has-type': hasSearchTypes }"
        :placeholder="placeholder"
        autocomplete="off"
        @focus="onFocus"
        @blur="onBlur"
        @keydown.enter="onSubmit"
        @keydown.esc="closePanel"
        @input="onInput"
      />

      <!-- 搜索类型下拉选择器 -->
      <div
        v-if="hasSearchTypes"
        ref="typeRef"
        class="searchbox-type-drop"
        :class="{ 'searchbox-type-drop--open': showTypeMenu }"
        @mousedown.prevent="toggleTypeMenu"
      >
        <span class="searchbox-type-label">{{ currentTypeLabel }}</span>
        <svg
          class="searchbox-type-chevron"
          width="10"
          height="6"
          viewBox="0 0 10 6"
          fill="none"
          stroke="currentColor"
          stroke-width="1.5"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <path d="M1 1l4 4 4-4" />
        </svg>

        <!-- 下拉菜单 -->
        <transition name="type-menu-fade">
          <div v-show="showTypeMenu" class="searchbox-type-menu">
            <div
              v-for="st in searchTypes"
              :key="st.key"
              class="searchbox-type-option"
              :class="{
                active: selectedType === st.key,
                disabled: st.disabled,
              }"
              @mousedown.prevent="selectType(st.key)"
            >
              {{ st.label }}
            </div>
          </div>
        </transition>
      </div>

      <!-- 清除按钮 -->
      <button
        v-if="keyword"
        class="searchbox-clear"
        :class="{ 'searchbox-clear--has-type': hasSearchTypes }"
        @mousedown.prevent="clear"
        aria-label="清除"
      >
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
          <path d="M18.3 5.71a1 1 0 00-1.41 0L12 10.59 7.11 5.7A1 1 0 005.7 7.11L10.59 12 5.7 16.89a1 1 0 101.41 1.41L12 13.41l4.89 4.89a1 1 0 001.41-1.41L13.41 12l4.89-4.89a1 1 0 000-1.4z" />
        </svg>
      </button>
    </div>

    <!-- 搜索历史下拉面板 -->
    <transition name="panel-fade">
      <div v-show="showPanel" class="searchbox-panel">
        <div class="panel-header">
          <span>搜索历史</span>
          <button
            v-if="history.length > 0"
            class="panel-action"
            @mousedown.prevent="clearHistory"
          >
            清空
          </button>
        </div>

        <div v-if="history.length === 0 && tags.length === 0" class="panel-empty">
          暂无搜索历史
        </div>

        <div
          v-for="item in history"
          :key="item"
          class="panel-item"
          @mousedown.prevent="selectHistory(item)"
        >
          <svg
            class="panel-item-icon"
            width="14"
            height="14"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
          >
            <circle cx="12" cy="12" r="10" />
            <polyline points="12 6 12 12 16 14" />
          </svg>
          <span>{{ item }}</span>
        </div>

        <!-- 热门标签快捷入口 -->
        <template v-if="tags.length > 0">
          <div class="panel-divider" />
          <div class="panel-header">
            <span>热门标签</span>
          </div>
          <div class="panel-tags">
            <button
              v-for="tag in tags"
              :key="tag"
              class="panel-tag-btn"
              @mousedown.prevent="selectTag(tag)"
            >
              {{ tag }}
            </button>
          </div>
        </template>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { onClickOutside } from '@vueuse/core'
import { useSearchHistory } from '@/composables/useSearchHistory'

// ======================== 类型 ========================

export interface SearchTypeOption {
  key: string
  label: string
  disabled?: boolean
}

// ======================== Props & Emits ========================

const props = withDefaults(
  defineProps<{
    mode?: 'compact' | 'hero'
    placeholder?: string
    /** 搜索类型选项（有值时输入框右侧出现类型下拉） */
    searchTypes?: SearchTypeOption[]
    /** 默认选中的搜索类型 */
    defaultType?: string
    /** 热门标签（显示在下拉面板中，点击触发 search:tag 事件） */
    tags?: string[]
  }>(),
  {
    mode: 'compact',
    placeholder: '搜索文章...',
    searchTypes: () => [],
    defaultType: '',
    tags: () => [],
  },
)

const emit = defineEmits<{
  search: [keyword: string, type?: string]
  'update:type': [type: string]
  'search:tag': [tag: string]
}>()

// ======================== 计算属性 ========================

const hasSearchTypes = computed(() => props.searchTypes.length > 0)

const currentTypeLabel = computed(() => {
  const current = props.searchTypes.find((s) => s.key === selectedType.value)
  return current?.label || ''
})

// ======================== 状态 ========================

const { searchHistory: history, add, clear: clearHistory } = useSearchHistory()

const rootRef = ref<HTMLDivElement>()
const inputRef = ref<HTMLInputElement>()
const typeRef = ref<HTMLDivElement>()
const keyword = ref('')
const isFocused = ref(false)
const showPanel = ref(false)
const showTypeMenu = ref(false)

const selectedType = ref<string>(
  props.defaultType || props.searchTypes.find((s) => !s.disabled)?.key || '',
)

watch(
  () => props.defaultType,
  (val) => {
    if (val) selectedType.value = val
  },
)

// ======================== 交互 ========================

function toggleTypeMenu() {
  showTypeMenu.value = !showTypeMenu.value
}

function selectType(key: string) {
  const opt = props.searchTypes.find((s) => s.key === key)
  if (opt?.disabled) return
  selectedType.value = key
  showTypeMenu.value = false
  emit('update:type', key)
}

function onFocus() {
  isFocused.value = true
  showPanel.value = true
}

function onInput() {
  if (props.mode === 'hero') {
    showPanel.value = true
  }
}

function onBlur() {
  isFocused.value = false
  setTimeout(() => {
    showPanel.value = false
  }, 200)
}

function closePanel() {
  showPanel.value = false
  showTypeMenu.value = false
  inputRef.value?.blur()
}

function onSubmit() {
  const trimmed = keyword.value.trim()
  if (!trimmed) return

  closePanel()
  add(trimmed)
  emit('search', trimmed, selectedType.value)
}

function clear() {
  keyword.value = ''
  inputRef.value?.focus()
}

function selectHistory(item: string) {
  keyword.value = item
  closePanel()
  add(item)
  emit('search', item, selectedType.value)
}

function selectTag(tag: string) {
  closePanel()
  emit('search:tag', tag)
}

onClickOutside(rootRef, () => {
  showPanel.value = false
  showTypeMenu.value = false
})
</script>

<style scoped>
/* ======================== 容器 ======================== */
.searchbox {
  position: relative;
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', 'Segoe UI', Roboto, sans-serif;
}

/* ======================== 输入框包装 ======================== */
.searchbox-input-wrap {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

/* ======================== 搜索图标 ======================== */
.searchbox-icon {
  position: absolute;
  left: 12px;
  color: #86868b;
  cursor: pointer;
  transition: color 0.2s ease;
  flex-shrink: 0;
  z-index: 1;
}

.searchbox-icon--focus {
  color: #1d1d1f;
}

/* ======================== 输入框 ======================== */
.searchbox-input {
  width: 100%;
  padding: 0 36px 0 40px;
  height: var(--sb-input-height, 40px);
  font-size: var(--sb-font-size, 14px);
  color: #1d1d1f;
  background: rgba(0, 0, 0, 0.04);
  border: 1.5px solid transparent;
  border-radius: var(--sb-radius, 10px);
  outline: none;
  transition: all 0.2s ease;
  font-family: inherit;
  box-sizing: border-box;
}

.searchbox-input--has-type {
  padding-right: 120px;
}

.searchbox-input::placeholder {
  color: #aeaeb2;
}

.searchbox-input:focus {
  background: #ffffff;
  border-color: rgba(0, 122, 255, 0.45);
  box-shadow: 0 0 0 3px rgba(0, 122, 255, 0.08);
}

/* ======================== 搜索类型下拉选择器 ======================== */
.searchbox-type-drop {
  position: absolute;
  right: 36px;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border-radius: 6px;
  cursor: pointer;
  user-select: none;
  transition: background 0.15s ease;
  z-index: 2;
}

.searchbox-type-drop:hover {
  background: rgba(0, 122, 255, 0.08);
}

.searchbox-type-drop--open {
  background: rgba(0, 122, 255, 0.08);
}

.searchbox-type-label {
  font-size: 12px;
  font-weight: 600;
  color: #6e6e73;
  white-space: nowrap;
  transition: color 0.15s ease;
}

.searchbox-type-drop:hover .searchbox-type-label,
.searchbox-type-drop--open .searchbox-type-label {
  color: #0071e3;
}

.searchbox-type-chevron {
  transition: transform 0.2s ease;
  flex-shrink: 0;
}

.searchbox-type-drop--open .searchbox-type-chevron {
  transform: rotate(180deg);
}

/* ---- 类型下拉菜单 ---- */
.searchbox-type-menu {
  position: absolute;
  top: calc(100% + 6px);
  right: 0;
  min-width: 110px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(24px) saturate(200%);
  -webkit-backdrop-filter: blur(24px) saturate(200%);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 10px;
  box-shadow:
    0 8px 28px rgba(0, 0, 0, 0.1),
    0 1px 3px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  z-index: 1030;
}

.searchbox-type-option {
  padding: 8px 14px;
  font-size: 13px;
  font-weight: 500;
  color: #1d1d1f;
  cursor: pointer;
  transition: background 0.12s ease;
  white-space: nowrap;
}

.searchbox-type-option:hover:not(.disabled) {
  background: rgba(0, 122, 255, 0.08);
  color: #0071e3;
}

.searchbox-type-option.active {
  color: #0071e3;
  background: rgba(0, 122, 255, 0.06);
}

.searchbox-type-option.disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

/* ---- 菜单过渡 ---- */
.type-menu-fade-enter-active {
  transition: all 0.15s ease;
}

.type-menu-fade-leave-active {
  transition: all 0.1s ease;
}

.type-menu-fade-enter-from,
.type-menu-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px) scale(0.97);
}

/* ======================== 清除按钮 ======================== */
.searchbox-clear {
  position: absolute;
  right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  padding: 0;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.08);
  color: #8e8e93;
  cursor: pointer;
  transition: all 0.15s ease;
  z-index: 2;
}

.searchbox-clear--has-type {
  right: 8px;
}

.searchbox-clear:hover {
  background: rgba(0, 0, 0, 0.14);
  color: #1d1d1f;
}

/* ======================== 搜索历史面板 ======================== */
.searchbox-panel {
  position: absolute;
  top: calc(var(--sb-input-height, 40px) + 6px);
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(24px) saturate(200%);
  -webkit-backdrop-filter: blur(24px) saturate(200%);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.08),
    0 1px 3px rgba(0, 0, 0, 0.04);
  z-index: 1020;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px 8px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: #aeaeb2;
}

.panel-action {
  padding: 2px 6px;
  font-size: 12px;
  font-weight: 500;
  color: #0071e3;
  background: none;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-family: inherit;
  text-transform: none;
  letter-spacing: normal;
  transition: background 0.15s ease;
}

.panel-action:hover {
  background: rgba(0, 113, 227, 0.06);
}

.panel-empty {
  padding: 20px 16px;
  text-align: center;
  font-size: 13px;
  color: #aeaeb2;
}

.panel-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  font-size: 14px;
  color: #1d1d1f;
  cursor: pointer;
  transition: background-color 0.12s ease;
}

.panel-item:hover {
  background: rgba(0, 0, 0, 0.04);
}

.panel-item-icon {
  color: #c7c7cc;
  flex-shrink: 0;
}

/* ---- 标签快捷入口 ---- */
.panel-divider {
  margin: 6px 16px;
  border: none;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.panel-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px 16px 14px;
}

.panel-tag-btn {
  padding: 5px 12px;
  font-size: 13px;
  font-weight: 500;
  color: #6e6e73;
  background: rgba(0, 0, 0, 0.04);
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.15s ease;
}

.panel-tag-btn:hover {
  color: #0071e3;
  background: rgba(0, 122, 255, 0.08);
}

/* ======================== 过渡 ======================== */
.panel-fade-enter-active {
  transition: all 0.18s ease;
}

.panel-fade-leave-active {
  transition: all 0.12s ease;
}

.panel-fade-enter-from,
.panel-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ======================== Hero 模式 ======================== */
.searchbox--hero {
  --sb-input-height: 52px;
  --sb-font-size: 17px;
  --sb-radius: 14px;
}

.searchbox--hero .searchbox-input {
  background: rgba(0, 0, 0, 0.03);
  border-color: rgba(0, 0, 0, 0.06);
}

.searchbox--hero .searchbox-input:focus {
  background: #ffffff;
  border-color: rgba(0, 122, 255, 0.5);
  box-shadow:
    0 0 0 4px rgba(0, 122, 255, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04);
}

.searchbox--hero .searchbox-icon {
  left: 16px;
  width: 20px;
  height: 20px;
}

.searchbox--hero .searchbox-input {
  padding-left: 46px;
}

.searchbox--hero .searchbox-input--has-type {
  padding-right: 140px;
}

.searchbox--hero .searchbox-type-drop {
  right: 44px;
}

.searchbox--hero .searchbox-type-label {
  font-size: 13px;
}

/* ======================== 移动端 ======================== */
@media (max-width: 768px) {
  .searchbox--hero {
    --sb-input-height: 48px;
    --sb-font-size: 16px;
    --sb-radius: 12px;
  }

  .searchbox-input--has-type {
    padding-right: 110px;
  }

  .searchbox--hero .searchbox-input--has-type {
    padding-right: 130px;
  }

  .searchbox-type-label {
    font-size: 11px;
  }

  .searchbox-type-drop {
    gap: 3px;
    padding: 3px 8px;
    right: 32px;
  }

  .searchbox-panel {
    border-radius: 10px;
  }
}
</style>
