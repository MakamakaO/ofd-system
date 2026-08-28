import request from '../utils/request'

// 认证相关接口封装。
// 对应后端 /auth 和 /user 下的登录、注册、获取当前用户信息接口。

// 用户登录，返回 token、过期时间和基础登录结果。
export function loginApi(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 用户注册。
export function registerApi(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 获取当前登录用户信息，用于初始化导航、个人中心和权限态。
export function getUserInfoApi() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}
