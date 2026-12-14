import 'vue-router'
import type { Role } from '@/stores/auth'

declare module 'vue-router' {
  interface RouteMeta {
    /** 页面标题，显示在浏览器标签上 */
    title?: string
    /** 访问该页面所需的身份，不填表示无需登录 */
    role?: Role
  }
}

export {}
