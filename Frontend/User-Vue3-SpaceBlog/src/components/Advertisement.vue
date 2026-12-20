<template>
  <div v-if="!loading && ads.length > 0" class="advertisement-container">
    <!-- 左切换按钮 -->
    <button
      v-if="ads.length > 1"
      class="ad-arrow ad-arrow-left"
      @click="prev"
      :disabled="currentIndex === 0"
      aria-label="上一个广告"
    >
      <el-icon><ArrowLeft /></el-icon>
    </button>

    <!-- 广告卡片（带切换动画） -->
    <div class="ad-card-wrapper">
      <Transition :name="'ad-slide-' + direction" mode="out-in">
        <!-- v-if 收窄 currentAd 非空（外层已保证 ads.length>0，恒真） -->
        <div v-if="currentAd" class="ad-card" :key="currentAd.id">
          <!-- 广告图片 -->
          <div v-if="currentAd.imageUrl" class="ad-image-wrapper">
            <img
              :src="currentAd.imageUrl"
              :alt="currentAd.title"
              class="ad-image"
              @error="handleImageError"
            />
          </div>

          <!-- 广告文字内容 -->
          <div class="ad-body">
            <h4 v-if="currentAd.title" class="ad-title">{{ currentAd.title }}</h4>
            <p v-if="currentAd.content" class="ad-content">{{ currentAd.content }}</p>

            <!-- 操作按钮 -->
            <el-button
              v-if="currentAd.linkUrl"
              type="primary"
              class="ad-link-button"
              @click="handleClick"
            >
              {{ currentAd.linkText || '了解更多' }}
            </el-button>
          </div>
        </div>
      </Transition>

      <!-- 指示器圆点 -->
      <div v-if="ads.length > 1" class="ad-dots">
        <span
          v-for="(ad, idx) in ads"
          :key="ad.id"
          class="ad-dot"
          :class="{ active: idx === currentIndex }"
          @click="goTo(idx)"
        ></span>
      </div>
    </div>

    <!-- 右切换按钮 -->
    <button
      v-if="ads.length > 1"
      class="ad-arrow ad-arrow-right"
      @click="next"
      :disabled="currentIndex === ads.length - 1"
      aria-label="下一个广告"
    >
      <el-icon><ArrowRight /></el-icon>
    </button>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getAdvertisementList, type AdvertisementVO } from '@/api/advertisement'

const props = withDefaults(defineProps<{
  /** 广告位置，用于筛选特定位置的广告 */
  location?: string
}>(), {
  location: undefined
})

const ads = ref<AdvertisementVO[]>([])
const currentIndex = ref(0)
const loading = ref(true)
/** 切换方向：left=向左滑出（点右箭头/下一页），right=向右滑出（点左箭头/上一页） */
const direction = ref<'left' | 'right'>('left')

const currentAd = computed(() => ads.value[currentIndex.value] ?? null)

/** 切换到上一个广告 */
function prev() {
  if (currentIndex.value > 0) {
    direction.value = 'right'
    currentIndex.value--
  }
}

/** 切换到下一个广告 */
function next() {
  if (currentIndex.value < ads.value.length - 1) {
    direction.value = 'left'
    currentIndex.value++
  }
}

/** 跳转到指定广告 */
function goTo(index: number) {
  if (index >= 0 && index < ads.value.length && index !== currentIndex.value) {
    direction.value = index > currentIndex.value ? 'left' : 'right'
    currentIndex.value = index
  }
}

/** 点击广告按钮：跳转到链接 URL */
function handleClick() {
  const ad = currentAd.value
  if (!ad?.linkUrl) return

  // 如果 URL 没有协议前缀，自动补全 https://
  let href = ad.linkUrl.trim()
  if (!/^https?:\/\//i.test(href)) {
    href = 'https://' + href
  }

  // 通过创建 <a> 标签模拟点击跳转，避免被浏览器弹窗拦截器阻止
  const a = document.createElement('a')
  a.href = href
  a.target = '_blank'
  a.rel = 'noopener noreferrer'
  a.click()
}

/** 图片加载失败时隐藏 */
function handleImageError(e: Event) {
  const img = e.target as HTMLImageElement
  img.style.display = 'none'
}

/** 加载广告列表 */
async function fetchAds() {
  loading.value = true
  try {
    ads.value = await getAdvertisementList(props.location)
    currentIndex.value = 0
  } catch {
    ads.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAds()
})

// 当 location 变化时重新加载
watch(() => props.location, () => {
  fetchAds()
})
</script>

<style scoped>
.advertisement-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
}

/* ===== 左右箭头 ===== */
.ad-arrow {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 50%;
  background: var(--el-bg-color);
  color: var(--el-text-color-regular);
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.2s;
  font-size: 16px;
  padding: 0;
}

.ad-arrow:not(:disabled):hover {
  background: var(--el-color-primary-light-9);
  border-color: #409eff;
  color: #409eff;
}

.ad-arrow:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

/* ===== 卡片包装器 ===== */
.ad-card-wrapper {
  flex: 1;
  min-width: 0;
  /* 防止切换动画时卡片滑出容器 */
  overflow: hidden;
}

/* ===== 卡片 ===== */
.ad-card {
  background: var(--el-bg-color);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: box-shadow 0.3s;
}

.ad-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

/* ===== 图片 ===== */
.ad-image-wrapper {
  width: 100%;
  aspect-ratio: 16 / 9;
  overflow: hidden;
  background: var(--el-fill-color-light);
}

.ad-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* ===== 文字区域 ===== */
.ad-body {
  padding: 16px;
}

.ad-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ad-content {
  margin: 0 0 14px;
  font-size: 14px;
  color: var(--el-text-color-regular);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.ad-link-button {
  width: 100%;
}

/* ===== 指示器圆点 ===== */
.ad-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 12px;
}

.ad-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--el-border-color-darker);
  cursor: pointer;
  transition: background 0.2s, transform 0.2s;
}

.ad-dot.active {
  background: #409eff;
  transform: scale(1.25);
}

.ad-dot:hover:not(.active) {
  background: var(--el-text-color-secondary);
}

/* ===== 卡片切换动画 ===== */

/* 向左滑动（下一张） */
.ad-slide-left-enter-active,
.ad-slide-left-leave-active {
  transition: all 0.3s ease;
}

.ad-slide-left-enter-from {
  opacity: 0;
  transform: translateX(40px);
}

.ad-slide-left-leave-to {
  opacity: 0;
  transform: translateX(-40px);
}

/* 向右滑动（上一张） */
.ad-slide-right-enter-active,
.ad-slide-right-leave-active {
  transition: all 0.3s ease;
}

.ad-slide-right-enter-from {
  opacity: 0;
  transform: translateX(-40px);
}

.ad-slide-right-leave-to {
  opacity: 0;
  transform: translateX(40px);
}
</style>
