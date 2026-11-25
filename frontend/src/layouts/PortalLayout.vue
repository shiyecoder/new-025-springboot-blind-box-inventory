<template>
  <div>
    <div class="pnav">
      <div class="brand">
        <span class="mk">盲</span>
        <b style="font-size: 15px; letter-spacing: 0.08em">盲盒星球 · BLINDBOX</b>
      </div>
      <div class="links">
        <router-link
          v-for="item in links"
          :key="item.path"
          :to="item.path"
          :class="{ on: route.path === item.path }"
        >{{ item.name }}</router-link>
      </div>
      <div class="row">
        <span class="tiny" style="color: rgba(255, 255, 255, 0.66)">
          {{ (state.userInfo && state.userInfo.realName) || '' }} · {{ roleName }}
        </span>
        <el-avatar :size="28" :src="avatar" style="border: 1px solid rgba(255, 94, 156, 0.55)">
          {{ (state.userInfo && state.userInfo.realName ? state.userInfo.realName[0] : '玩') }}
        </el-avatar>
        <router-link to="/account" class="tiny" style="color: rgba(255, 255, 255, 0.78)">个人中心</router-link>
        <el-button link size="small" style="color: rgba(255, 255, 255, 0.8)" @click="onLogout">退出</el-button>
      </div>
    </div>
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { state, clearSession, ROLE_NAME } from '@/store/user'

const route = useRoute()
const router = useRouter()
const avatar = computed(() => (state.userInfo && state.userInfo.avatar) || undefined)
const role = computed(() => (state.userInfo && state.userInfo.roleCode) || 'PLAYER')
const roleName = computed(() => ROLE_NAME[role.value] || '玩家')

const FALLBACK = [
  { name: '抽盒大厅', path: '/player/home' },
  { name: '抽盒记录', path: '/player/records' },
  { name: '重复款兑换', path: '/player/exchange' },
  { name: '集卡进度', path: '/player/collection' },
  { name: '我的端盒', path: '/player/orders' }
]

/** 导航优先用后端按角色下发的菜单，取不到时用固定项 */
const links = computed(() => {
  const menus = state.menus || []
  const flat = []
  menus.forEach((m) => {
    if (m.path && m.path.startsWith('/player')) flat.push({ name: m.name, path: m.path, sort: m.sort })
    ;(m.children || []).forEach((c) => {
      if (c.path && c.path.startsWith('/player')) flat.push({ name: c.name, path: c.path, sort: c.sort })
    })
  })
  if (!flat.length) return FALLBACK
  return flat.sort((a, b) => (a.sort || 0) - (b.sort || 0))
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
