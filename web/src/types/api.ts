/** 后端统一返回结构，与 server 里的 ApiResponse 对应。code 为 0 表示成功。 */
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}
