import { defineStore } from 'pinia'
import { loginApi, getUserInfoApi } from '../api/auth'
import { setToken, getToken, clearAuthStorage } from '../utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  actions: {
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

    async getUserInfo() {
      const res = await getUserInfoApi()

      if (res.code !== 200) {
        throw new Error(res.message || '获取用户信息失败')
      }

      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    },

    logout() {
      this.token = ''
      this.userInfo = {}
      clearAuthStorage()
    }
  }
})
