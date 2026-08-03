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
          <SearchBox mode="compact" placeholder="搜索文章..." :search-types="headerSearchTypes" default-type="article" @search="onSearch" />
        </div>
      </div>

      <!-- 右侧 -->
      <div class="right">
        <!-- 桌面端头像 -->
        <div class="nav-items desktop-only">
          <el-dropdown trigger="hover" placement="bottom-end">
            <el-avatar :size="40" :src="avatarUrl" class="avatar-hover">
              <img :src="avatarUrl" @error="handleAvatarError" />
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu v-if="isLoggedIn">
                <el-dropdown-item @click="goToEditor($event)">
                  <el-icon><EditPen /></el-icon>
                  发表文章
                </el-dropdown-item>
                <el-dropdown-item @click="goToPerson($event)">
                  <el-icon><User /></el-icon>
                  个人中心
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

        <!-- 移动端菜单开关 -->
        <div class="mobile-toggle mobile-only" @click="toggleMobileMenu">
          <el-icon :size="24" color="#606266">
            <Close v-if="isMobileMenuOpen" />
            <IconMenu v-else />
          </el-icon>
        </div>
      </div>
    </div>

    <!-- 移动端菜单抽屉 -->
    <transition name="mobile-menu-slide">
      <div v-show="isMobileMenuOpen" class="mobile-menu">
        <div class="mobile-menu-content">
          <!-- 移动端搜索 -->
          <div class="mobile-search-section">
            <SearchBox mode="compact" placeholder="搜索文章..." :search-types="headerSearchTypes" default-type="article" @search="onMobileSearch" />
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
import { User, SwitchButton, Menu as IconMenu, Close, EditPen } from '@element-plus/icons-vue'
import { ref, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useSmartNavigate } from '@/composables/useSmartNavigate'
import { useUserStore } from '@/stores/user'
import { openLogin, openRegister } from '@/utils/authModal'
import { logout } from '@/api/auth'
import { removeUserInfoItem } from '@/utils/Storage'
import SearchBox from '@/components/search/SearchBox.vue'
import type { SearchTypeOption } from '@/components/search/SearchBox.vue'

// ======================== 路由 & 状态 ========================

const router = useRouter()
const { navigate } = useSmartNavigate()
const userStore = useUserStore()
const isLoggedIn = computed(() => !!userStore.userInfo)
const avatarUrl = computed(() => userStore.avatarUrl)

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

const headerSearchTypes: SearchTypeOption[] = [
  { key: 'article', label: '文章', disabled: false },
  { key: 'tag', label: '标签', disabled: false },
  { key: 'user', label: '用户', disabled: false },
]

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

// ======================== 移动端菜单 ========================

const isMobileMenuOpen = ref(false)

function toggleMobileMenu() {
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
      ElMessage.error('登出失败')
    })
}

function goToPerson(event?: MouseEvent) {
  navigate('/Person', event)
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
  background-color: #ffffff;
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
  background-color: #f5f5f5;
}

/* 移动端菜单抽屉 */
.mobile-menu {
  position: fixed;
  top: 64px;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #fff;
  z-index: 999;
  overflow-y: auto;
  overscroll-behavior: contain;
  -webkit-overflow-scrolling: touch;
  border-top: 1px solid #eee;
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
  color: #303133;
  padding: 16px;
  border-radius: 8px;
  background-color: #f9fafc;
  cursor: pointer;
  transition: all 0.2s;
  min-height: 48px;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.mobile-nav-item:active {
  background-color: #ecf5ff;
  color: #409eff;
}

.mobile-user-section {
  margin-top: auto;
  padding-top: 24px;
  border-top: 1px solid #eee;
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
  background-color: #f5f7fa;
}

.username {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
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
  background-color: #fef0f0;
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
