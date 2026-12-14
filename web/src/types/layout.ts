/** 侧边栏菜单项 */
export interface AppMenu {
  /** 路由地址，同时作为菜单高亮的依据 */
  path: string
  title: string
  /** @element-plus/icons-vue 里的图标组件名，已在 main.ts 全局注册 */
  icon: string
}
