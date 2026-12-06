import { createRouter, createWebHashHistory } from 'vue-router'
import { store, setToken } from './store'
import { get } from './request'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/login', component: () => import('./views/Login.vue') },
    {
      path: '/',
      component: () => import('./views/Layout.vue'),
      redirect: '/followup/dashboard',
      children: [{ path: 'followup/:biz', component: () => import('./views/DynamicView.vue') }]
    },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

export async function loadUser() {
  const info = await get('/system/user/getInfo')
  store.user = info.data.user
  store.permissions = info.data.permissions || []
  store.roles = info.data.roles || []
  const r = await get('/system/menu/getRouters')
  const root = (r.data || []).find((m) => m.path === '/followup')
  store.menus = root ? root.children || [] : []
}

router.beforeEach(async (to) => {
  if (to.path === '/login') return true
  if (!store.token) return '/login'
  if (!store.user) {
    try {
      await loadUser()
    } catch (e) {
      setToken('')
      return '/login'
    }
  }
  return true
})

export default router
