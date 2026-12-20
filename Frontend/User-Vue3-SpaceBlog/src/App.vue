<script setup lang="ts">
import './assets/styles/reset.css' // 引入全局样式
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import ThemeToggle from '@/components/ThemeToggle.vue'
import Header from '@/components/Header.vue'
import Footer from '@/components/Footer.vue'
import AuthModalHost from '@/components/auth/AuthModalHost.vue'

const route = useRoute()

// 判断当前路由是否需要显示顶栏（排除 Login 和 Register）
const showHeader = computed(() => {
  return route.name !== 'Login' && route.name !== 'Register'
})
</script>

<template>
  <!-- el-container 默认 flex-direction:row（子项横排），
       必须改成 column 才能让 Header/main/Footer 纵向堆叠，
       否则 Footer 会被 flex 横排到右侧一列，把 main 挤到左边 -->
  <el-container class="app-container">
    <Header v-if="showHeader" />
    <ThemeToggle v-else class="auth-theme-toggle" />
    <el-main :class="{ 'with-header': showHeader, 'profile-main': route.name === 'Person' }">
      <router-view></router-view>
    </el-main>
    <Footer />
    <AuthModalHost />
  </el-container>
</template>

<style scoped>
.auth-theme-toggle {
  position: fixed;
  top: 12px;
  right: 16px;
  z-index: 1000;
  background: var(--el-bg-color);
}

.app-container {
  /* el-container 默认 flex-direction:row，子项会横排；
     改成 column 让 Header/main/Footer 纵向堆叠，Footer 落在底部 */
  flex-direction: column;
  min-height: 100vh;
}
/* 注意：el-main 保持默认 block 布局，不设 flex，
   以免破坏其内部页面组件（如 Home 的 flex-row 左右布局） */
.with-header {
  margin-top: 64px; /* 为固定头部留出空间 */
}
@media (max-width: 768px) {
  .profile-main {
    padding: 0;
  }
}
</style>
