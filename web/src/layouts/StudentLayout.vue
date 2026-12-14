<script setup lang="ts">
import AppLayout from '@/layouts/AppLayout.vue'
import type { AppMenu } from '@/types/layout'

// 学生端菜单：新增页面时在这里加一项，并在 router 的 /student 下注册对应路由
const menus: AppMenu[] = [{ path: '/student/home', title: '我的作文', icon: 'Notebook' }]
</script>

<template>
  <AppLayout :menus="menus" />
</template>
