<template>
  <div class="card">
    <div class="card-head">
      <h3>端盒订单</h3>
      <div class="row">
        <el-select v-model="query.status" class="filter-select" placeholder="全部状态" clearable>
          <el-option label="待发货" :value="0" />
          <el-option label="已发货" :value="1" />
          <el-option label="已签收" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索订单号" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="订单号" min-width="190">
        <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
      </el-table-column>
      <el-table-column label="系列" min-width="160">
        <template #default="{ row }">
          <div class="row">
            <img class="tb-img" :src="row.cover" :alt="row.seriesName" />
            {{ row.seriesName }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="玩家" width="110">
        <template #default="{ row }">{{ row.playerName }}</template>
      </el-table-column>
      <el-table-column label="盒数" width="90" align="right">
        <template #default="{ row }"><span class="mono">{{ row.quantity }}</span></template>
      </el-table-column>
      <el-table-column label="金额" width="120" align="right">
        <template #default="{ row }"><span class="mono">¥{{ money(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <span class="tag" :class="ORDER_STATUS[row.status].type === 'success' ? 'ok'
            : ORDER_STATUS[row.status].type === 'warning' ? 'warn'
            : ORDER_STATUS[row.status].type === 'danger' ? 'danger' : ''">
            <span class="dot" />{{ ORDER_STATUS[row.status].text }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="150">
        <template #default="{ row }"><span class="tiny mono">{{ formatTime(row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="快递单号" min-width="130">
        <template #default="{ row }"><span class="mono tiny">{{ row.expressNo || '—' }}</span></template>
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
import { operatorOrders } from '@/api'
import { formatTime, money, ORDER_STATUS } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ status: null, keyword: '', page: 1, size: 10 })

async function reload() {
  loading.value = true
  try {
    const data = await operatorOrders(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(reload)
</script>
