import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const APP_TITLE = '作文批改与学情分析系统'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/auth/LoginView.vue'),
      meta: { title: '登录' },
    },

    // 教师端：加页面时在 children 里加一条，再到 TeacherLayout 的菜单里加一项
    {
      path: '/teacher',
      component: () => import('@/layouts/TeacherLayout.vue'),
      meta: { role: 'teacher' },
      children: [
        { path: '', redirect: '/teacher/dashboard' },
        {
          path: 'dashboard',
          name: 'teacher-dashboard',
          component: () => import('@/views/teacher/DashboardView.vue'),
          meta: { title: '学情看板' },
        },
      ],
    },

    // 学生端
    {
      path: '/student',
      component: () => import('@/layouts/StudentLayout.vue'),
      meta: { role: 'student' },
      children: [
        { path: '', redirect: '/student/home' },
        {
          path: 'home',
          name: 'student-home',
          component: () => import('@/views/student/HomeView.vue'),
          meta: { title: '我的作文' },
        },
      ],
    },

    { path: '/:pathMatch(.*)*', redirect: '/login' },
  ],
})

// 子路由会继承父路由的 meta，所以这里读到的 role 是整段路径要求的身份
router.beforeEach((to) => {
  const auth = useAuthStore()
  const requiredRole = to.meta.role

  if (requiredRole === undefined) return true
  if (auth.role === null) return { path: '/login', query: { redirect: to.fullPath } }
  // 已登录但身份不符：回到自己身份的首页
  if (auth.role !== requiredRole) {
    return auth.role === 'teacher' ? '/teacher/dashboard' : '/student/home'
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · ${APP_TITLE}` : APP_TITLE
})

export default router
