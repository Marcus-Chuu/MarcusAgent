import axios from 'axios'

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123/api',
  timeout: 15000,
  headers: { Accept: 'application/json' }
})

// EventSource 不支持自定义请求头，使用 Axios 的 URL 编码能力生成 SSE 地址。
export function createSseUrl(path, params = {}) {
  return api.getUri({ url: path, params })
}
