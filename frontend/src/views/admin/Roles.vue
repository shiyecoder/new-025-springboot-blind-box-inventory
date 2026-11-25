<template>
  <div class="grid" style="grid-template-columns: 1.45fr 1fr">
    <div class="card" style="margin: 0">
      <div class="card-head">
        <h3>角色列表</h3>
        <span class="tiny muted">「菜单管理」不出现在分配树中</span>
      </div>
      <el-table :data="roles" v-loading="loading" style="width: 100%">
        <el-table-column prop="code" label="编码" min-width="110">
          <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
        </el-table-column>
        <el-table-column prop="name" label="角色名" min-width="110" />
        <el-table-column prop="remark" label="职责说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="用户数" width="90" align="right">
          <template #default="{ row }"><span class="mono">{{ row.userCount }}</span></template>
        </el-table-column>
        <el-table-column label="已分配菜单" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ row.menuCount }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="row.code === 'ADMIN'" @click="openAssign(row)">
              分配菜单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager-wrap"><span class="tiny muted">共 {{ roles.length }} 条</span></div>
    </div>

    <div class="card" style="margin: 0">
      <div class="card-head">
        <h3>{{ current ? `为「${current.name}」分配菜单` : '分配菜单' }}</h3>
        <span v-if="current" class="tag">{{ current.code }}</span>
      </div>
      <div class="card-body">
        <div v-if="!current" class="muted small" style="padding: 30px 0; text-align: center">
          请从左侧选择一个角色
        </div>
        <template v-else>
          <el-tree
            ref="treeRef"
            :data="menuTree"
            node-key="id"
            show-checkbox
            default-expand-all
            :props="{ label: 'name', children: 'children' }"
          />
          <div class="between" style="margin-top: 16px">
            <span class="tiny muted">管理员固定拥有全部菜单，无需分配</span>
            <div class="row">
              <el-button @click="resetTree">重置</el-button>
              <el-button type="primary" @click="submit">保存</el-button>
            </div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminRoles, adminMenus, roleMenus, assignMenus } from '@/api'

const loading = ref(false)
const roles = ref([])
const menuTree = ref([])
const current = ref(null)
const treeRef = ref(null)

async function load() {
  loading.value = true
  try {
    roles.value = await adminRoles()
    menuTree.value = await adminMenus()
  } finally {
    loading.value = false
  }
}

async function openAssign(row) {
  current.value = row
  await nextTick()
  const ids = await roleMenus(row.id)
  treeRef.value.setCheckedKeys(ids || [], false)
}

function resetTree() {
  if (current.value) openAssign(current.value)
}

async function submit() {
  const ids = [
    ...treeRef.value.getCheckedKeys(),
    ...treeRef.value.getHalfCheckedKeys()
  ]
  await assignMenus(current.value.id, ids)
  ElMessage.success('菜单分配已保存，该角色下次登录生效')
  load()
}

onMounted(load)
</script>
