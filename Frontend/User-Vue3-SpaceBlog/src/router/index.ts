import { createRouter, createWebHistory } from 'vue-router'
import Home from '@/views/Home.vue'
import Login from '@/views/Login.vue'
import { getUserInfoItem, getSessionUserInfoItem } from '@/utils/Storage';
import { openLogin } from '@/utils/authModal';
import Register from '@/views/Register.vue';
import Person from '@/views/Person.vue';
import ArticleEditor from '@/views/ArticleEditor.vue';

interface Routermeta {
  requiresAuth: boolean; // 是否需要登录
  title: string; // 页面标题
  permissions: string[] | null; // 访问权限控制
}


const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: {
      requiresAuth: false, // 标记该路由需要登录才能访问
      title: '首页', // 页面标题
      permissions: null // 访问权限控制
    }
  },
  {
    path: '/Login',
    name: 'Login',
    component: Login,
    meta: {
      requiresAuth: false, // 标记该路由需要登录才能访问
      title: '登录', // 页面标题
      permissions: null // 访问权限控制
    }
  },
    {
    path: '/Register',
    name: 'Register',
    component: Register,
    meta: {
      requiresAuth: false, // 标记该路由需要登录才能访问
      title: '注册', // 页面标题
      permissions: null // 访问权限控制
    }
  },
    {
    path: '/Person',
    name: 'Person',
    component: Person,
    meta: {
      requiresAuth: false, // 标记该路由需要登录才能访问
      title: '个人中心', // 页面标题
      permissions: null // 访问权限控制
    }
  },
  {
    path: '/editor',
    name: 'ArticleEditor',
    component: ArticleEditor,
    meta: {
      requiresAuth: true,
      title: '发布文章',
      permissions: null
    }
  },
  {
    path: '/editor-v2',
    name: 'ArticleEditorV2',
    component: () => import('@/views/ArticleEditorV2.vue'),
    meta: {
      requiresAuth: true,
      title: '发布文章 (Markdown)',
      permissions: null
    }
  },
  {
    path: '/article/:userId(\\d+)/:articleId(\\d+)',
    name: 'ArticleDetailV2',
    component: () => import('@/views/ArticleDetailV2.vue'),
    meta: {
      requiresAuth: false,
      title: '文章详情',
      permissions: null
    }
  },
  {
    path: '/:userId(\\d+)/:articleId(\\d+)',
    name: 'ArticleDetail',
    component: () => import('@/views/ArticleDetail.vue'), // 懒加载
    meta: {
      requiresAuth: false,
      title: '文章详情',
      permissions: null
    }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue'),
    meta: {
      requiresAuth: false,
      title: '搜索',
      permissions: null
    }
  },
  {
    path: '/tag-search',
    name: 'TagSearch',
    component: () => import('@/views/TagSearch.vue'),
    meta: {
      requiresAuth: false,
      title: '标签搜索',
      permissions: null
    }
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('@/views/Messages.vue'),
    meta: {
      requiresAuth: true, // 消息中心需要登录才能访问
      title: '消息中心',
      permissions: null
    }
  }
]
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to ,from, next) => {
  // to：要去的目标路由（比如首页）
  // from：从哪个路由来（比如登录页）
  // next：放行/跳转的函数（必须调用，否则路由会卡住）
  if (to.meta.requiresAuth) {
    // Token 已改为 HttpOnly Cookie 存储，无法从 JS 读取
    // 改用本地存储的用户信息判断登录状态（非敏感信息，仅用于 UI 快速判断）
    // 实际的权限验证由后端 Cookie + Spring Security 保证
    const userInfo = getSessionUserInfoItem() || getUserInfoItem()
    if (userInfo && userInfo.id) {
      next()
    } else {
      openLogin({
        source: 'route-guard',
        pendingRoute: to.fullPath
      })
      next(false)
    }
  }else {
    next()
  }
})

// 全局后置守卫：跳转后执行
router.afterEach((to) => {
  // 跳转后修改页面标题（假设路由配置中 meta 有 title）
  // 始终以 "- SpaceBlog" 结尾，保证标签页后缀统一
  const title = typeof to.meta.title === 'string' ? to.meta.title : ''
  document.title = title ? `${title} - SpaceBlog` : 'SpaceBlog'
})

export default router
