<template>
  <div class="app">
    <aside class="side" :class="themeKey">
      <div class="brand">
        <span class="mk">{{ theme.mark }}</span>{{ theme.title }}
      </div>
      <template v-for="group in groups" :key="group.label">
        <div class="grp">{{ group.label }}</div>
        <router-link
          v-for="item in group.items"
          :key="item.path"
          :to="item.path"
          class="item"
          :class="{ on: route.path === item.path }"
        >
          <el-icon><component :is="item.icon" /></el-icon>{{ item.name }}
        </router-link>
      </template>
      <div class="foot">
        <router-link to="/account" class="item">
          <el-icon><User /></el-icon>个人信息
        </router-link>
      </div>
    </aside>

    <div class="main">
      <div class="topbar">
        <div class="crumb">{{ currentGroup }} / {{ currentName }}</div>
        <div class="row">
          <el-tag size="small" :type="theme.tagType" effect="plain">{{ roleName }}</el-tag>
          <el-avatar :size="30" :src="avatar">
            {{ (state.userInfo && state.userInfo.realName ? state.userInfo.realName[0] : '用') }}
          </el-avatar>
          <span class="small">{{ (state.userInfo && state.userInfo.realName) || '' }}</span>
          <el-button link size="small" @click="onLogout">退出</el-button>
        </div>
      </div>
      <div class="content" :class="{ fit: route.meta.fit }">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  User, Grid, Box, Odometer, Refresh, SetUp, ShoppingCart, Van, Goods, Bell,
  List, DataAnalysis, Coin, Files, Document, Plus
} from '@element-plus/icons-vue'
import { state, clearSession, ROLE_NAME } from '@/store/user'

const route = useRoute()
const router = useRouter()

/** 三个后台角色的侧栏底色，一眼区分角色 */
const THEME = {
  ADMIN: { key: 'a', bg: '', mark: '管', title: '盲盒星球 · 平台管理', tagType: 'primary' },
  OPERATOR: { key: 'o', mark: '运', title: '盲盒星球 · 运营台', tagType: 'warning' },
  WAREHOUSE: { key: 'w', mark: '仓', title: '盲盒星球 · 仓储台', tagType: 'success' }
}

const role = computed(() => (state.userInfo && state.userInfo.roleCode) || 'OPERATOR')
const theme = computed(() => THEME[role.value] || THEME.OPERATOR)
const themeKey = computed(() => theme.value.key)
const roleName = computed(() => ROLE_NAME[role.value] || '用户')
const avatar = computed(() => (state.userInfo && state.userInfo.avatar) || undefined)

const ICONS = {
  dashboard: Grid, setting: SetUp, user: User, role: Refresh, menu: List, notice: Bell,
  log: Document, box: Box, grid: Goods, percent: Odometer, swap: Refresh, cart: ShoppingCart,
  truck: Van, stock: Coin, plus: Plus, bell: Bell, cards: Files, list: List, chart: DataAnalysis
}

/** 「菜单管理」按需求文档硬性第 12 条隐藏，不进入侧栏，也不进入分配菜单树 */
const HIDDEN = ['/account', '/admin/menus']

const groups = computed(() => {
  const menus = state.menus || []
  if (!menus.length) return fallbackGroups()
  const result = []
  const singles = []
  menus.forEach((m) => {
    if (HIDDEN.includes(m.path)) return
    const kids = (m.children || []).filter((c) => c.path && !HIDDEN.includes(c.path))
    if (kids.length) {
      result.push({
        label: m.name,
        items: kids.map((c) => ({ name: c.name, path: c.path, icon: ICONS[c.icon] || Grid }))
      })
    } else if (m.path && !HIDDEN.includes(m.path)) {
      singles.push({ name: m.name, path: m.path, icon: ICONS[m.icon] || Grid })
    }
  })
  if (singles.length) result.unshift({ label: '工作台', items: singles })
  return result
})

function fallbackGroups() {
  if (role.value === 'ADMIN') {
    return [
      { label: '工作台', items: [{ name: '平台总览', path: '/admin/dashboard', icon: Grid }] },
      {
        label: '系统设置',
        items: [
          { name: '用户管理', path: '/admin/users', icon: User },
          { name: '角色管理', path: '/admin/roles', icon: Refresh },
          { name: '公告管理', path: '/admin/notices', icon: Bell },
          { name: '操作日志', path: '/admin/logs', icon: Document }
        ]
      }
    ]
  }
  if (role.value === 'WAREHOUSE') {
    return [
      { label: '工作台', items: [{ name: '仓储看板', path: '/warehouse/board', icon: Grid }] },
      {
        label: '库存',
        items: [
          { name: '库存同步', path: '/warehouse/stock', icon: Coin },
          { name: '补货申请', path: '/warehouse/replenish', icon: Plus }
        ]
      },
      { label: '履约', items: [{ name: '发货处理', path: '/warehouse/shipments', icon: Van }] }
    ]
  }
  return [
    { label: '工作台', items: [{ name: '运营看板', path: '/operator/board', icon: Grid }] },
    {
      label: '盲池配置',
      items: [
        { name: '系列管理', path: '/operator/series', icon: Box },
        { name: '款式与概率', path: '/operator/figures', icon: Goods }
      ]
    },
    { label: '风控', items: [{ name: '概率核对', path: '/operator/probability', icon: Odometer }] },
    {
      label: '交易',
      items: [
        { name: '兑换审核', path: '/operator/exchanges', icon: Refresh },
        { name: '端盒订单', path: '/operator/orders', icon: ShoppingCart }
      ]
    },
    { label: '活动公告', items: [{ name: '活动公告', path: '/operator/notices', icon: Bell }] }
  ]
}

const currentName = computed(() => {
  for (const g of groups.value) {
    const hit = g.items.find((i) => i.path === route.path)
    if (hit) return hit.name
  }
  return '工作台'
})
const currentGroup = computed(() => {
  for (const g of groups.value) {
    if (g.items.some((i) => i.path === route.path)) return g.label
  }
  return '工作台'
})

async function onLogout() {
  try {
    await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
    clearSession()
    router.push('/login')
  } catch (e) {
    /* 取消 */
  }
}
</script>
