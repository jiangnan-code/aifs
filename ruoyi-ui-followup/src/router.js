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
  // 随访菜单按业务流程分在多个一级菜单下，这里取所有组件为 followup/<biz>/index 的页面
  const menus = []
  // 工作台在完整后台里并入了首页、菜单隐藏；独立管理端没有首页，这里照常显示
  const walk = (list) =>
    (list || []).forEach((m) =>
      m.children?.length ? walk(m.children) : String(m.component || '').startsWith('followup/') && menus.push(m.path === 'dashboard' ? { ...m, hidden: false } : m)
    )
  walk(r.data)
  store.menus = menus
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
