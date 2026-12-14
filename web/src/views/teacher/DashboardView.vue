<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ping, type PingResult } from '@/api/system'

type BackendState = 'checking' | 'up' | 'down'

const backend = ref<BackendState>('checking')
const pingResult = ref<PingResult | null>(null)
const errorMessage = ref('')

// 骨架阶段只用它验证「页面 → Vite 代理 → 后端」是否连通，后续替换为真实的学情统计接口
onMounted(async () => {
  try {
    pingResult.value = await ping()
    backend.value = 'up'
  } catch (error) {
    backend.value = 'down'
    errorMessage.value = error instanceof Error ? error.message : String(error)
  }
})
</script>

<template>
  <div class="dashboard">
    <el-card class="dashboard__status" shadow="never">
      <template #header>
        <div class="dashboard__status-header">
          <span>后端连通性</span>
          <el-tag v-if="backend === 'checking'" type="info">检测中</el-tag>
          <el-tag v-else-if="backend === 'up'" type="success">已连接</el-tag>
          <el-tag v-else type="danger">未连接</el-tag>
        </div>
      </template>

      <el-descriptions v-if="backend === 'up'" :column="3" border>
        <el-descriptions-item label="服务">{{ pingResult?.service }}</el-descriptions-item>
        <el-descriptions-item label="配置档">{{ pingResult?.profile }}</el-descriptions-item>
        <el-descriptions-item label="后端时间">{{ pingResult?.time }}</el-descriptions-item>
      </el-descriptions>

      <el-alert
        v-else-if="backend === 'down'"
        type="error"
        :closable="false"
        title="连不上后端"
        :description="errorMessage"
      />

      <el-skeleton v-else :rows="2" animated />
    </el-card>

    <el-row :gutter="16">
      <el-col v-for="placeholder in ['班级学情概览', '待复核作文', '常见问题分布']" :key="placeholder" :span="8">
        <el-card shadow="never" class="dashboard__placeholder">
          <template #header>{{ placeholder }}</template>
          <el-empty description="待开发" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dashboard__status-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
