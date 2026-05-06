const TOKEN_KEY = 'token'
const TOKEN_EXPIRES_AT_KEY = 'tokenExpiresAt'
const LAST_ACTIVE_AT_KEY = 'lastActiveAt'
const USER_INFO_KEY = 'userInfo'
const IDLE_TIMEOUT = 30 * 60 * 1000
const ACTIVITY_SYNC_INTERVAL = 30 * 1000

let lastActivitySyncTime = 0

// 从 JWT payload 中解析 exp。
// 这里只做前端本地兜底，不参与签名校验，真正的 token 合法性仍以后端验证为准。
function parseTokenExpireAt(token) {
  if (!token) {
    return 0
  }

  try {
    const payload = JSON.parse(window.atob(token.split('.')[1]))
    return payload.exp ? payload.exp * 1000 : 0
  } catch (error) {
    return 0
  }
}

export function getTokenExpireAt() {
  // 优先取后端登录时返回的 expiresAt；如果本地没有，再回退解析 JWT exp 字段。
  const savedExpireAt = Number(localStorage.getItem(TOKEN_EXPIRES_AT_KEY) || 0)
  if (savedExpireAt > 0) {
    return savedExpireAt
  }

  const token = localStorage.getItem(TOKEN_KEY)
  return parseTokenExpireAt(token)
}

export function getToken() {
  const token = localStorage.getItem(TOKEN_KEY)
  if (!token) {
    return ''
  }

  // 每次取 token 时都顺带检查绝对过期时间和空闲超时，避免“本地有 token 就一直算登录”。
  if (!isSessionValid()) {
    clearAuthStorage()
    return ''
  }

  return token
}

export function setToken(token, expiresAt) {
  localStorage.setItem(TOKEN_KEY, token)

  // 后端显式返回过期时间时直接落库；没有则从 JWT payload 中兜底解析。
  const tokenExpireAt = Number(expiresAt) || parseTokenExpireAt(token)
  if (tokenExpireAt > 0) {
    localStorage.setItem(TOKEN_EXPIRES_AT_KEY, String(tokenExpireAt))
  }

  updateSessionActivity(true)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(TOKEN_EXPIRES_AT_KEY)
  localStorage.removeItem(LAST_ACTIVE_AT_KEY)
}

export function clearAuthStorage() {
  removeToken()
  localStorage.removeItem(USER_INFO_KEY)
}

// 记录用户最近一次有效操作时间，用于前端实现空闲超时登出。
export function updateSessionActivity(force = false) {
  const token = localStorage.getItem(TOKEN_KEY)
  if (!token) {
    return
  }

  const now = Date.now()
  // 活跃时间不需要每个请求都写 localStorage，这里做一个轻量节流。
  if (!force && now - lastActivitySyncTime < ACTIVITY_SYNC_INTERVAL) {
    return
  }

  localStorage.setItem(LAST_ACTIVE_AT_KEY, String(now))
  lastActivitySyncTime = now
}

export function getLastActiveAt() {
  return Number(localStorage.getItem(LAST_ACTIVE_AT_KEY) || 0)
}

export function isTokenExpired() {
  const expireAt = getTokenExpireAt()
  return expireAt > 0 && Date.now() >= expireAt
}

export function isIdleExpired() {
  const lastActiveAt = getLastActiveAt()
  if (!lastActiveAt) {
    return false
  }
  return Date.now() - lastActiveAt >= IDLE_TIMEOUT
}

export function isSessionValid() {
  const token = localStorage.getItem(TOKEN_KEY)
  if (!token) {
    return false
  }

  // 会话有效 = token 未过期 且 用户未空闲超时。
  return !isTokenExpired() && !isIdleExpired()
}
