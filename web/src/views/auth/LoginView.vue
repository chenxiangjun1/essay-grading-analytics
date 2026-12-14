<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

// 框架阶段还没有登录接口，先按所选身份直接进入，方便预览两套布局
function enterAs(role: 'teacher' | 'student') {
  auth.loginAs(role, role === 'teacher' ? '示例教师' : '示例学生')
  router.push(role === 'teacher' ? '/teacher/dashboard' : '/student/home')
}
</script>

<template>
  <div class="login">
    <el-card class="login__card">
      <h1 class="login__title">作文批改与学情分析系统</h1>
      <p class="login__subtitle">基于大语言模型 · 教师复核后发布</p>

      <div class="login__actions">
        <el-button type="primary" size="large" @click="enterAs('teacher')">以教师身份进入</el-button>
        <el-button size="large" @click="enterAs('student')">以学生身份进入</el-button>
      </div>

      <p class="login__hint">框架阶段尚未接入登录，先选择身份预览页面。</p>
    </el-card>
  </div>
</template>

<style scoped>
.login {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(135deg, #e0eaff 0%, #f5f7fa 100%);
}

.login__card {
  width: 400px;
  text-align: center;
}

.login__title {
  margin: 0 0 8px;
  font-size: 22px;
  color: #303133;
}

.login__subtitle {
  margin: 0 0 32px;
  font-size: 13px;
  color: #909399;
}

.login__actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.login__actions .el-button {
  width: 100%;
  margin-left: 0;
}

.login__hint {
  margin: 24px 0 0;
  font-size: 12px;
  color: #909399;
}
</style>
