<script setup lang="ts">
import AppLayout from '@/layouts/AppLayout.vue'
import type { AppMenu } from '@/types/layout'

// 教师端菜单：新增页面时在这里加一项，并在 router 的 /teacher 下注册对应路由
const menus: AppMenu[] = [{ path: '/teacher/dashboard', title: '学情看板', icon: 'DataAnalysis' }]
</script>

<template>
  <AppLayout :menus="menus" />
</template>
