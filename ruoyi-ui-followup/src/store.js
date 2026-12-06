import { reactive } from 'vue'

export const store = reactive({
  token: localStorage.getItem('fu_token') || '',
  user: null,
  permissions: [],
  roles: [],
  menus: []
})

export function setToken(t) {
  store.token = t
  localStorage.setItem('fu_token', t)
}

export function clearAuth() {
  store.token = ''
  store.user = null
  store.permissions = []
  store.menus = []
  localStorage.removeItem('fu_token')
}

export function hasPermi(p) {
  if (!p) return true
  const list = Array.isArray(p) ? p : [p]
  return store.permissions.includes('*:*:*') || list.some((x) => store.permissions.includes(x))
}
