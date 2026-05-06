import axios from 'axios'
import { clearAuthStorage, getToken, updateSessionActivity } from './auth'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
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
        clearAuthStorage()
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default request
