/**
 * 搜索历史管理 — 共享 composable
 *
 * 从 Header.vue 中提取，统一管理 localStorage 中搜索历史的读写与上限。
 */
import { ref } from 'vue'
import {
  getSearchHistoryItem,
  setSearchHistoryItem,
  removeSearchHistoryItem,
} from '@/utils/Storage'

/** 搜索历史最大保留条数 */
const MAX_HISTORY = 10

/** 搜索历史响应式状态（单例，跨组件共享） */
const searchHistory = ref<string[]>(loadHistory())

function loadHistory(): string[] {
  const raw = getSearchHistoryItem()
  if (Array.isArray(raw)) return raw
  if (typeof raw === 'string' && raw.trim()) return [raw.trim()]
  return []
}

function persist() {
  setSearchHistoryItem(JSON.stringify(searchHistory.value))
}

export function useSearchHistory() {
  /** 添加一条搜索记录（去重 + 上限截断） */
  function add(keyword: string) {
    const trimmed = keyword.trim()
    if (!trimmed) return

    const idx = searchHistory.value.indexOf(trimmed)
    if (idx !== -1) {
      searchHistory.value.splice(idx, 1)
    }

    searchHistory.value.unshift(trimmed)
    if (searchHistory.value.length > MAX_HISTORY) {
      searchHistory.value.pop()
    }

    persist()
  }

  /** 清空所有历史 */
  function clear() {
    searchHistory.value = []
    removeSearchHistoryItem()
  }

  return {
    searchHistory,
    add,
    clear,
  }
}
