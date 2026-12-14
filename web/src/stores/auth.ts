import { ref } from 'vue'
import { defineStore } from 'pinia'

export type Role = 'teacher' | 'student'

/** 登录态。框架阶段没有登录接口，先用它保存身份，决定进哪套布局。 */
export const useAuthStore = defineStore('auth', () => {
  const role = ref<Role | null>(null)
  const name = ref('')

  function loginAs(asRole: Role, asName: string) {
    role.value = asRole
    name.value = asName
  }

  function logout() {
    role.value = null
    name.value = ''
  }

  return { role, name, loginAs, logout }
})
