import { createRouter, createWebHistory } from 'vue-router'
import { state, homePath, loadMenus } from '@/store/user'

/**
 * 路由按角色分区，路径与后端 sys_menu.path 完全一致，
 * 侧栏由后端按角色下发的菜单渲染，这里只做兜底与权限拦截。
 */
const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },

  /* ---------------- 平台管理员 ---------------- */
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { fit: true } },
      { path: 'users', component: () => import('@/views/admin/Users.vue') },
      { path: 'roles', component: () => import('@/views/admin/Roles.vue') },
      { path: 'menus', component: () => import('@/views/admin/Menus.vue') },
      { path: 'notices', component: () => import('@/views/admin/Notices.vue') },
      { path: 'logs', component: () => import('@/views/admin/Logs.vue') }
    ]
  },

  /* ---------------- 运营 ---------------- */
  {
    path: '/operator',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { role: 'OPERATOR' },
    children: [
      { path: '', redirect: '/operator/board' },
      { path: 'board', component: () => import('@/views/operator/Board.vue'), meta: { fit: true } },
      { path: 'series', component: () => import('@/views/operator/Series.vue') },
      { path: 'figures', component: () => import('@/views/operator/Figures.vue') },
      { path: 'probability', component: () => import('@/views/operator/Probability.vue') },
      { path: 'exchanges', component: () => import('@/views/operator/Exchanges.vue') },
      { path: 'orders', component: () => import('@/views/operator/Orders.vue') },
      { path: 'notices', component: () => import('@/views/operator/Notices.vue') }
    ]
  },

  /* ---------------- 仓库 ---------------- */
  {
    path: '/warehouse',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { role: 'WAREHOUSE' },
    children: [
      { path: '', redirect: '/warehouse/board' },
      { path: 'board', component: () => import('@/views/warehouse/Board.vue'), meta: { fit: true } },
      { path: 'stock', component: () => import('@/views/warehouse/Stock.vue') },
      { path: 'replenish', component: () => import('@/views/warehouse/Replenish.vue') },
      { path: 'shipments', component: () => import('@/views/warehouse/Shipments.vue') }
    ]
  },

  /* ---------------- 玩家 ---------------- */
  {
    path: '/player',
    component: () => import('@/layouts/PortalLayout.vue'),
    meta: { role: 'PLAYER' },
    children: [
      { path: '', redirect: '/player/home' },
      { path: 'home', component: () => import('@/views/player/Home.vue') },
      { path: 'series/:id', component: () => import('@/views/player/SeriesDetail.vue') },
      { path: 'draw/:id', component: () => import('@/views/player/Draw.vue') },
      { path: 'records', component: () => import('@/views/player/Records.vue') },
      { path: 'exchange', component: () => import('@/views/player/Exchange.vue') },
      { path: 'collection', component: () => import('@/views/player/Collection.vue') },
      { path: 'orders', component: () => import('@/views/player/Orders.vue') }
    ]
  },

  /* ---------------- 个人信息（所有角色） ---------------- */
  { path: '/account', component: () => import('@/views/common/Account.vue') },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  if (to.meta.public) return true
  if (!state.token) return '/login'
  const role = state.userInfo && state.userInfo.roleCode
  const need = to.matched.find((r) => r.meta && r.meta.role)
  if (need && need.meta.role !== role) {
    return homePath(role)
  }
  if (!state.loaded) {
    try {
      await loadMenus()
      state.loaded = true
    } catch (e) {
      /* 菜单加载失败不阻塞页面，布局里有兜底菜单 */
    }
  }
  return true
})

export default router
