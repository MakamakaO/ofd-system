import { defineStore } from 'pinia'
import { loginApi, getUserInfoApi } from '../api/auth'
import { setToken, getToken, clearAuthStorage } from '../utils/auth'

// 登录态与当前用户信息的全局状态。
// token 负责接口鉴权，userInfo 负责导航区和页面身份展示。
export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  actions: {
    // 执行登录请求并在成功后建立本地会话。
    async login(loginForm) {
      const res = await loginApi(loginForm)

      if (res.code !== 200) {
        throw new Error(res.message || '登录失败')
      }

      const token = res.data.token
      this.token = token
      setToken(token, res.data.expiresAt)
      return res
    },

    // 拉取当前登录用户资料，并同步到 Pinia 与 localStorage。
    async getUserInfo() {
      const res = await getUserInfoApi()

      if (res.code !== 200) {
        throw new Error(res.message || '获取用户信息失败')
      }

      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    },

    // 清空本地会话和用户资料。
    logout() {
      this.token = ''
      this.userInfo = {}
      clearAuthStorage()
    }
  }
})
