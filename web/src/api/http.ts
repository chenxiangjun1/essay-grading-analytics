import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '@/types/api'

const http = axios.create({
  // 开发时由 Vite 代理转给后端，部署后由 Nginx 转发，页面里只写相对路径
  baseURL: '/api',
  timeout: 15000,
})

/**
 * 发请求并取出统一返回结构里的 data。
 * 业务失败和网络错误都会让 Promise 变为 rejected，并统一弹出提示，调用方只需处理成功分支。
 */
export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  try {
    const response = await http.request<ApiResponse<T>>(config)
    const body = response.data

    if (body.code !== 0) {
      ElMessage.error(body.message || '请求失败')
      throw new Error(body.message || `请求失败（code=${body.code}）`)
    }
    return body.data
  } catch (error) {
    if (axios.isAxiosError(error)) {
      // 后端出错时会带上 ApiResponse 作为响应体，优先显示后端给出的原因
      const serverMessage = (error.response?.data as ApiResponse | undefined)?.message
      ElMessage.error(
        serverMessage ?? (error.response ? `请求失败（HTTP ${error.response.status}）` : '无法连接服务器'),
      )
    }
    throw error
  }
}
