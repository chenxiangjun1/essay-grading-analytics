<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { AppMenu } from '@/types/layout'

defineProps<{ menus: AppMenu[] }>()

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const roleLabels = { teacher: '教师端', student: '学生端' }

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="layout__aside">
      <div class="layout__brand">作文批改与学情分析</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#1f2d3d"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        class="layout__menu"
      >
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <el-icon>
            <component :is="menu.icon" />
          </el-icon>
          <span>{{ menu.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header">
        <span class="layout__role">
          {{ auth.role ? roleLabels[auth.role] : '' }}
        </span>
        <el-dropdown>
          <span class="layout__user">
            {{ auth.name }}
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout__main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}

.layout__aside {
  display: flex;
  flex-direction: column;
  background: #1f2d3d;
}

.layout__brand {
  padding: 0 20px;
  font-size: 16px;
  font-weight: 600;
  line-height: 60px;
  color: #fff;
  white-space: nowrap;
}

.layout__menu {
  flex: 1;
  border-right: none;
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
}

.layout__role {
  font-size: 15px;
  font-weight: 600;
}

.layout__user {
  display: flex;
  align-items: center;
  cursor: pointer;
  outline: none;
}

.layout__main {
  background: #f5f7fa;
}
</style>
