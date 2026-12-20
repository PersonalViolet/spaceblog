<template>
  <el-header class="header">
    <div class="header-content">
      <!-- 左侧 -->
      <div class="left">
        <div class="logo">
          <span>SpaceBlog</span>
        </div>
        <div class="header-buttons desktop-only">
          <el-button
            class="header-button"
            v-for="button in headerbuttons"
            :key="button.text"
            :type="button.type || 'default'"
            text
            @click="handleButtonClick(button.text, $event)"
          >
            <span>{{ button.text }}</span>
          </el-button>
        </div>
      </div>

      <!-- 中间：桌面端搜索框 -->
      <div class="center desktop-only">
        <div class="header-search">
          <SearchBox mode="compact" placeholder="搜索文章、用户、标签" @search="onSearch" />
        </div>
      </div>

      <!-- 右侧 -->
      <div class="right">
        <ThemeToggle />
        <!-- 桌面端头像 -->
        <div class="nav-items desktop-only">
          <el-dropdown trigger="hover" placement="bottom-end">
            <el-avatar :size="40" :src="avatarUrl" class="avatar-hover">
              <img :src="avatarUrl" @error="handleAvatarError" />
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu v-if="isLoggedIn">
                <el-dropdown-item @click="goToPerson($event)">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="goToEditor($event)">
                  <el-icon><EditPen /></el-icon>
                  发表文章
                </el-dropdown-item>
                <el-dropdown-item @click="goToMessages($event)">
                  <el-icon><Bell /></el-icon>
                  消息中心
                  <span v-if="unreadTotal > 0" class="message-badge">
                    {{ unreadTotal > 99 ? '99+' : unreadTotal }}
                  </span>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
              <el-dropdown-menu v-else>
                <el-dropdown-item @click="openLogin({ source: 'manual' })">
                  <el-icon><User /></el-icon>
                  登录
                </el-dropdown-item>
                <el-dropdown-item @click="openRegister({ source: 'manual' })">
                  <el-icon><EditPen /></el-icon>
                  注册
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleRequireAuth(goToPerson)">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <!-- 移动端目录入口（文章详情页有目录时显示，动态注入） -->
        <div
          class="mobile-toc-toggle"
          v-if="tocStore.tocList.length > 0"
          @click="toggleTocPanel"
          title="目录"
        >
          <el-icon :size="24" color="var(--el-text-color-regular)"><List /></el-icon>
        </div>

        <!-- 移动端菜单开关 -->
        <div class="mobile-toggle mobile-only" @click="toggleMobileMenu">
          <el-icon :size="24" color="var(--el-text-color-regular)">
            <Close v-if="isMobileMenuOpen" />
            <IconMenu v-else />
          </el-icon>
        </div>
      </div>
    </div>

    <!-- 移动端目录面板（覆盖式，从 Header 下拉展开） -->
    <transition name="mobile-menu-slide">
      <div v-show="isTocOpen" class="mobile-toc-panel">
        <div class="mobile-toc-panel-header">
          <span class="mobile-toc-panel-title">📑 目录</span>
          <el-icon class="toc-panel-close" @click="isTocOpen = false"><Close /></el-icon>
        </div>
        <ul class="mobile-toc-panel-list">
          <li
            v-for="(item, index) in tocStore.tocList"
            :key="item.id"
            :class="['toc-item', `toc-level-${item.level}`, { active: tocStore.activeIndex === index }]"
            @click="jumpToHeading(item.id)"
          >
            {{ item.text }}
          </li>
        </ul>
      </div>
    </transition>

    <!-- 移动端菜单抽屉 -->
    <transition name="mobile-menu-slide">
      <div v-show="isMobileMenuOpen" class="mobile-menu">
        <div class="mobile-menu-content">
          <!-- 移动端搜索 -->
          <div class="mobile-search-section">
            <SearchBox mode="compact" placeholder="搜索文章、用户、标签" @search="onMobileSearch" />
          </div>

          <!-- 移动端导航 -->
          <div class="mobile-nav-links">
            <div
              v-for="button in headerbuttons"
              :key="button.text"
              class="mobile-nav-item"
              @click="handleButtonClick(button.text, $event)"
            >
              {{ button.text }}
            </div>
          </div>

          <!-- 移动端用户信息 -->
          <div class="mobile-user-section">
            <template v-if="isLoggedIn">
              <div class="mobile-user-profile" @click="goToPerson">
                <el-avatar :size="36" :src="avatarUrl">
                  <img :src="avatarUrl" @error="handleAvatarError" />
                </el-avatar>
                <span class="username">个人中心</span>
              </div>
              <div class="mobile-message-entry" @click="goToMessages">
                <el-icon><Bell /></el-icon>
                <span class="username">消息中心</span>
                <span v-if="unreadTotal > 0" class="message-badge">
                  {{ unreadTotal > 99 ? '99+' : unreadTotal }}
                </span>
              </div>
              <div class="mobile-logout" @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </div>
            </template>
            <template v-else>
              <div class="mobile-user-profile" @click="goToLogin">
                <el-avatar :size="36" :src="avatarUrl">
                  <img :src="avatarUrl" @error="handleAvatarError" />
                </el-avatar>
                <span class="username">登录 / 注册</span>
              </div>
              <div class="mobile-auth-actions">
                <div class="mobile-nav-item mobile-login-btn" @click="goToLogin">
                  <el-icon><User /></el-icon>
                  <span>登录</span>
                </div>
                <div class="mobile-nav-item mobile-register-btn" @click="goToRegister">
                  <el-icon><EditPen /></el-icon>
                  <span>注册</span>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </transition>
  </el-header>
</template>

<script lang="ts" setup>
import { User, SwitchButton, Menu as IconMenu, Close, EditPen, List, Bell } from '@element-plus/icons-vue'
import { ref, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import { useUserStore } from '@/stores/user'
import { useArticleTocStore } from '@/stores/articleToc'
import { openLogin, openRegister } from '@/utils/authModal'
import { logout } from '@/api/auth'
import { removeUserInfoItem } from '@/utils/Storage'
import ThemeToggle from '@/components/ThemeToggle.vue'
import SearchBox from '@/components/search/SearchBox.vue'
import { getUnreadMessageCount } from '@/api/user/MessageApi'

// ======================== 路由 & 状态 ========================

const router = useRouter()
const route = useRoute()
const { navigate } = useSmartNavigate()
const userStore = useUserStore()
const tocStore = useArticleTocStore()
const isLoggedIn = computed(() => !!userStore.userInfo)
const avatarUrl = computed(() => userStore.avatarUrl)

// ======================== 未读消息数 ========================

const unreadTotal = ref(0)

/** 拉取未读消息总数，失败时按 0 处理，不影响导航栏其它功能 */
async function refreshUnreadTotal() {
  const id = Number(userStore.userInfo?.id)
  if (!Number.isFinite(id) || id <= 0) {
    unreadTotal.value = 0
    return
  }

  try {
    const result = await getUnreadMessageCount(id)
    const total = Number(result?.total)
    unreadTotal.value = Number.isFinite(total) && total > 0 ? total : 0
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
    unreadTotal.value = 0
  }
}

watch(
  isLoggedIn,
  (loggedIn) => {
    if (loggedIn) {
      refreshUnreadTotal()
    } else {
      unreadTotal.value = 0
    }
  },
  { immediate: true }
)

// 从消息中心离开时刷新未读数，保证读过的消息不再计入红点
watch(
  () => route.path,
  (path, previousPath) => {
    if (previousPath === '/messages' && path !== '/messages') {
      refreshUnreadTotal()
    }
  }
)

// ======================== 导航按钮 ========================

const headerbuttons = [
  { type: '', text: '首页' },
] as const

function handleButtonClick(text: string, event?: MouseEvent) {
  if (text === '首页') {
    navigate('/', event)
    return
  }
}

// ======================== 搜索 ========================

function onSearch(keyword: string, type?: string) {
  const query: Record<string, string> = { keyword }
  if (type) query.type = type
  router.push({ path: '/search', query })
}

function onMobileSearch(keyword: string, type?: string) {
  isMobileMenuOpen.value = false
  const query: Record<string, string> = { keyword }
  if (type) query.type = type
  router.push({ path: '/search', query })
}

// ======================== 头像 ========================

function handleAvatarError(e: Event) {
  const target = e.target as HTMLImageElement
  target.src = userStore.avatarUrl
  target.onerror = null
}

// ======================== 移动端目录面板 ========================
const isTocOpen = ref(false)

function toggleTocPanel() {
  // 与移动端菜单互斥
  isMobileMenuOpen.value = false
  isTocOpen.value = !isTocOpen.value
}

// 点击目录项：平滑滚动到对应标题并收起面板
function jumpToHeading(id: string) {
  isTocOpen.value = false
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

watch(isTocOpen, (open) => {
  if (open) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = ''
  }
})

// ======================== 移动端菜单 ========================

const isMobileMenuOpen = ref(false)

function toggleMobileMenu() {
  // 与移动端目录面板互斥
  isTocOpen.value = false
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

watch(isMobileMenuOpen, (open) => {
  if (open) {
    document.body.style.overflow = 'hidden'
    document.body.style.position = 'fixed'
    document.body.style.width = '100%'
  } else {
    document.body.style.overflow = ''
    document.body.style.position = ''
    document.body.style.width = ''
  }
})

onUnmounted(() => {
  document.body.style.overflow = ''
  document.body.style.position = ''
  document.body.style.width = ''
})

watch(
  () => router.currentRoute.value.fullPath,
  () => {
    isMobileMenuOpen.value = false
    isTocOpen.value = false
  },
)

// ======================== 用户操作 ========================

function handleLogout() {
  logout()
    .then(() => {
      removeUserInfoItem()
      userStore.clearUserInfo()
      ElMessage.success('登出成功')
    })
    .catch((err) => {
      console.error('登出失败:', err)
      // 登出接口返回错误（如登录凭证无效）时，仍清除本地缓存的用户数据
      removeUserInfoItem()
      userStore.clearUserInfo()
    })
}

function goToPerson(event?: MouseEvent) {
  navigate('/Person', event)
}

function goToMessages(event?: MouseEvent) {
  navigate('/messages', event)
}

function goToEditor(event?: MouseEvent) {
  navigate('/editor-v2', event)
}

function goToLogin(event?: MouseEvent) {
  navigate('/login', event)
}

function goToRegister(event?: MouseEvent) {
  navigate('/register', event)
}

function handleRequireAuth(action: () => void) {
  if (isLoggedIn.value) {
    action()
  } else {
    openLogin({ source: 'manual' })
  }
}
</script>

<style scoped>
/* ======================== 头像 ======================== */
.avatar-hover {
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-hover:hover {
  transform: scale(1.05);
  box-shadow: 0 0 8px rgba(0, 0, 0, 0.2);
}

/* ======================== Header 布局 ======================== */
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px !important;
  background-color: var(--el-bg-color);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  padding: 0 20px;
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
}

/* ---- 左侧 ---- */
.left {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-buttons .header-button span {
  display: inline-block;
  transition: transform 0.3s ease;
}

.header-buttons .header-button:hover span {
  transform: translateY(-2px);
}

/* ---- 中间 ---- */
.center {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.header-search {
  width: 90%;
  max-width: 560px;
}

/* ---- 右侧 ---- */
.right {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 20px;
  justify-content: flex-end;
}

.nav-items {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* ======================== 移动端 ======================== */
.mobile-only {
  display: none !important;
}

@media (max-width: 768px) {
  .desktop-only {
    display: none !important;
  }

  .mobile-only {
    display: flex !important;
  }

  .header {
    padding: 0 16px;
  }

  .left {
    justify-content: flex-start;
  }

  .right {
    gap: 6px;
    justify-content: flex-end;
  }
}

.mobile-toggle {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mobile-toggle:active {
  background-color: var(--el-fill-color-light);
}

/* 移动端目录入口（默认隐藏，<1024px 且文章有目录时显示） */
.mobile-toc-toggle {
  display: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
  align-items: center;
  justify-content: center;
}

.mobile-toc-toggle:active {
  background-color: var(--el-fill-color-light);
}

@media (max-width: 1024px) {
  .mobile-toc-toggle {
    display: flex;
  }
}

/* 移动端目录面板（从 Header 下拉） */
.mobile-toc-panel {
  position: fixed;
  top: 64px;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--el-bg-color);
  z-index: 999;
  overflow-y: auto;
  overscroll-behavior: contain;
  -webkit-overflow-scrolling: touch;
  border-top: 1px solid var(--el-border-color-light);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.mobile-toc-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid var(--el-border-color-light);
  position: sticky;
  top: 0;
  background: var(--el-bg-color);
  z-index: 1;
}

.mobile-toc-panel-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.toc-panel-close {
  cursor: pointer;
  color: var(--el-text-color-secondary);
  font-size: 18px;
  padding: 4px;
}

.toc-panel-close:active {
  color: var(--el-text-color-primary);
}

.mobile-toc-panel-list {
  list-style: none;
  padding: 8px 0 24px;
  margin: 0;
}

.mobile-toc-panel-list .toc-item {
  font-size: 15px;
  color: var(--el-text-color-regular);
  padding: 11px 16px;
  cursor: pointer;
  transition: all 0.15s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mobile-toc-panel-list .toc-item:active {
  background-color: var(--el-color-primary-light-9);
  color: #409eff;
}

.mobile-toc-panel-list .toc-item.active {
  color: #409eff;
  font-weight: 600;
  background-color: var(--el-color-primary-light-9);
}

.mobile-toc-panel-list .toc-level-2 { padding-left: 28px; }
.mobile-toc-panel-list .toc-level-3 { padding-left: 40px; }
.mobile-toc-panel-list .toc-level-4 { padding-left: 52px; }

/* 移动端菜单抽屉 */
.mobile-menu {
  position: fixed;
  top: 64px;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--el-bg-color);
  z-index: 999;
  overflow-y: auto;
  overscroll-behavior: contain;
  -webkit-overflow-scrolling: touch;
  border-top: 1px solid var(--el-border-color-light);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.mobile-menu-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 24px;
  min-height: calc(100% - 40px);
}

.mobile-search-section {
  padding-bottom: 10px;
}

.mobile-nav-links {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mobile-nav-item {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  padding: 16px;
  border-radius: 8px;
  background-color: var(--el-fill-color-light);
  cursor: pointer;
  transition: all 0.2s;
  min-height: 48px;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.mobile-nav-item:active {
  background-color: var(--el-color-primary-light-9);
  color: #409eff;
}

.mobile-user-section {
  margin-top: auto;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-light);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.mobile-user-profile {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.mobile-user-profile:active {
  background-color: var(--el-fill-color-light);
}

.username {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.message-badge {
  margin-left: auto;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  border-radius: 9px;
  background: #f56c6c;
  color: #ffffff;
  font-size: 12px;
  line-height: 18px;
  text-align: center;
}

.mobile-message-entry {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--el-text-color-primary);
  padding: 16px 12px;
  cursor: pointer;
  font-size: 16px;
  border-radius: 8px;
}

.mobile-message-entry:active {
  background-color: var(--el-fill-color-light);
}

.mobile-message-entry .message-badge {
  margin-left: 0;
}

.mobile-logout {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #f56c6c;
  padding: 16px 12px;
  cursor: pointer;
  font-size: 16px;
  border-radius: 8px;
}

.mobile-logout:active {
  background-color: var(--el-color-danger-light-9);
}

.mobile-auth-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mobile-login-btn {
  color: #409eff;
}

.mobile-register-btn {
  color: #67c23a;
}

/* 菜单过渡动画 */
.mobile-menu-slide-enter-active,
.mobile-menu-slide-leave-active {
  transition: all 0.3s ease;
}

.mobile-menu-slide-enter-from,
.mobile-menu-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
