<template>
  <div class="card">
    <div class="card-head">
      <h3>操作日志</h3>
      <div class="row">
        <el-select v-model="query.module" class="filter-select" placeholder="全部模块" clearable>
          <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索操作 / 接口" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="时间" min-width="160">
        <template #default="{ row }"><span class="mono">{{ formatTime(row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column prop="operatorName" label="操作人" width="110" />
      <el-table-column label="模块" width="120">
        <template #default="{ row }"><span class="tag">{{ row.module }}</span></template>
      </el-table-column>
      <el-table-column prop="action" label="操作" min-width="170" />
      <el-table-column label="接口" min-width="240">
        <template #default="{ row }">
          <span class="mono tiny">{{ row.requestMethod }} {{ row.requestUri }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="130">
        <template #default="{ row }"><span class="mono tiny">{{ row.ip || '—' }}</span></template>
      </el-table-column>
      <el-table-column label="耗时" width="100" align="right">
        <template #default="{ row }"><span class="mono">{{ row.costMs }} ms</span></template>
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
import { adminLogs } from '@/api'
import { formatTime } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ module: '', keyword: '', page: 1, size: 10 })
const modules = ['系列管理', '款式管理', '兑换审核', '库存同步', '补货', '发货处理', '用户管理', '角色管理', '公告管理', '活动管理']

async function reload() {
  loading.value = true
  try {
    const data = await adminLogs(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(reload)
</script>
