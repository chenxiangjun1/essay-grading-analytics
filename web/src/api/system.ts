import { request } from './http'

export interface PingResult {
  service: string
  /** 后端当前生效的配置档：local（不连中间件）或 dev */
  profile: string
  time: string
}

/** 连通性检查，用来确认「页面 → 代理 → 后端」这条链路是通的 */
export function ping() {
  return request<PingResult>({ url: '/ping', method: 'GET' })
}
