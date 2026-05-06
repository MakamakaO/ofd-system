const TOKEN_KEY = 'token'
const TOKEN_EXPIRES_AT_KEY = 'tokenExpiresAt'
const LAST_ACTIVE_AT_KEY = 'lastActiveAt'
const USER_INFO_KEY = 'userInfo'
const IDLE_TIMEOUT = 30 * 60 * 1000
const ACTIVITY_SYNC_INTERVAL = 30 * 1000

let lastActivitySyncTime = 0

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

  if (!isSessionValid()) {
    clearAuthStorage()
    return ''
  }

  return token
}

export function setToken(token, expiresAt) {
  localStorage.setItem(TOKEN_KEY, token)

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

export function updateSessionActivity(force = false) {
  const token = localStorage.getItem(TOKEN_KEY)
  if (!token) {
    return
  }

  const now = Date.now()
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

  return !isTokenExpired() && !isIdleExpired()
}
