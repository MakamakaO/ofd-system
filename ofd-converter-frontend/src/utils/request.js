import axios from 'axios'
import { clearAuthStorage, getToken, updateSessionActivity } from './auth'

// 全项目统一使用的 Axios 实例。
// 负责挂载鉴权头、同步活跃时间，以及在 401 时清理本地会话。
const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      // 统一在请求拦截器里补 Authorization，页面层不用重复关心登录头。
      config.headers.Authorization = `Bearer ${token}`
      updateSessionActivity()
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      const status = error.response.status

      if (status === 401) {
        // 一旦后端明确返回未登录，前端直接清掉本地会话并回到登录页，避免进入半登录状态。
        clearAuthStorage()
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default request
