<template>
  <div class="card">
    <div class="card-head">
      <h3>用户列表</h3>
      <div class="row">
        <el-select v-model="query.roleCode" class="filter-select" placeholder="全部角色" clearable size="default">
          <el-option v-for="r in roles" :key="r.value" :label="r.label" :value="r.value" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索账号 / 姓名 / 手机" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="头像" width="80">
        <template #default="{ row }">
          <el-avatar :size="30" :src="row.avatar">{{ row.realName ? row.realName[0] : 'U' }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="realName" label="姓名" min-width="110" />
      <el-table-column prop="username" label="账号" min-width="120">
        <template #default="{ row }"><span class="mono">{{ row.username }}</span></template>
      </el-table-column>
      <el-table-column label="角色" min-width="110">
        <template #default="{ row }">
          <el-tag size="small" :type="roleType(row.roleCode)" effect="plain">
            {{ ROLE_LABEL[row.roleCode] || row.roleCode }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" min-width="130">
        <template #default="{ row }"><span class="mono">{{ row.phone || '—' }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="row.status === 1 ? 'ok' : 'danger'">
            <span class="dot" />{{ row.status === 1 ? '正常' : '禁用' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" min-width="160">
        <template #default="{ row }">{{ formatTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="right">
        <template #default="{ row }">
          <el-button link type="primary" :disabled="row.roleCode === 'ADMIN'" @click="toggle(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button link type="primary" @click="reset(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager-wrap">
      <span class="tiny muted">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="sizes, prev, pager, next"
        @change="reload"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminUsers, toggleUser, resetPassword } from '@/api'
import { formatTime, ROLE_LABEL } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const roles = [
  { value: 'ADMIN', label: '平台管理员' },
  { value: 'OPERATOR', label: '运营' },
  { value: 'WAREHOUSE', label: '仓库' },
  { value: 'PLAYER', label: '玩家' }
]
const query = reactive({ roleCode: '', keyword: '', page: 1, size: 10 })

function roleType(code) {
  return { ADMIN: 'primary', OPERATOR: 'warning', WAREHOUSE: 'success', PLAYER: 'info' }[code] || 'info'
}

async function reload() {
  loading.value = true
  try {
    const data = await adminUsers(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function toggle(row) {
  const word = row.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确认${word}账号「${row.username}」？`, '提示', { type: 'warning' })
    await toggleUser(row.id)
    ElMessage.success(`已${word}`)
    reload()
  } catch (e) {
    /* 取消 */
  }
}

async function reset(row) {
  try {
    await ElMessageBox.confirm(`确认将「${row.username}」的密码重置为初始密码？`, '提示', { type: 'warning' })
    const pwd = await resetPassword(row.id)
    ElMessageBox.alert(`初始密码为：${pwd}，请提醒用户首次登录后修改`, '重置成功')
  } catch (e) {
    /* 取消 */
  }
}

onMounted(reload)
</script>
