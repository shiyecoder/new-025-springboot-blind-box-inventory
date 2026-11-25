<template>
  <div class="card">
    <div class="card-head">
      <h3>菜单结构</h3>
      <span class="tiny muted">
        本页不在侧栏展示（需求要求隐藏菜单管理入口），仅可通过地址直接访问
      </span>
    </div>
    <el-table
      :data="tree"
      row-key="id"
      default-expand-all
      :tree-props="{ children: 'children' }"
      style="width: 100%"
    >
      <el-table-column prop="name" label="菜单名称" min-width="200" />
      <el-table-column prop="path" label="前端路由" min-width="200">
        <template #default="{ row }"><span class="mono tiny">{{ row.path || '—' }}</span></template>
      </el-table-column>
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag size="small" effect="plain" :type="row.menuType === 1 ? 'warning' : 'primary'">
            {{ row.menuType === 1 ? '目录' : '菜单' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="icon" label="图标" width="100">
        <template #default="{ row }"><span class="tiny muted">{{ row.icon || '—' }}</span></template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" align="right" />
      <el-table-column label="可见" width="80">
        <template #default="{ row }">
          <span class="tag" :class="row.visible === 1 ? 'ok' : 'danger'">
            {{ row.visible === 1 ? '可见' : '隐藏' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="可分配给角色" width="130">
        <template #default="{ row }">
          <span class="tag" :class="row.assignable === 1 ? 'ok' : 'warn'">
            {{ row.assignable === 1 ? '可分配' : '不可分配' }}
          </span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager-wrap">
      <span class="tiny muted">共 {{ count }} 个节点</span>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { adminAllMenus } from '@/api'

const tree = ref([])

const count = computed(() => {
  let n = 0
  const walk = (list) => {
    list.forEach((m) => {
      n++
      if (m.children && m.children.length) walk(m.children)
    })
  }
  walk(tree.value)
  return n
})

onMounted(async () => {
  tree.value = await adminAllMenus()
})
</script>
