<template>
  <div class="card">
    <div class="card-head tall">
      <div>
        <h3>发货处理</h3>
        <p class="tiny muted" style="margin-top: 4px">
          端盒订单在此登记快递单号完成发货；发货后玩家端状态变为「已发货」。
        </p>
      </div>
      <div class="row">
        <el-select v-model="query.status" class="filter-select" placeholder="全部状态" clearable>
          <el-option label="待发货" :value="0" />
          <el-option label="已发货" :value="1" />
          <el-option label="已签收" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="订单号 / 收货人" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="订单号" min-width="180">
        <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
      </el-table-column>
      <el-table-column label="系列" min-width="170">
        <template #default="{ row }">
          <div class="row">
            <img class="tb-img" :src="row.cover" :alt="row.seriesName" />
            {{ row.seriesName }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="收货信息" min-width="230">
        <template #default="{ row }">
          <div>{{ row.receiver }} <span class="tiny muted mono">{{ row.phone }}</span></div>
          <div class="tiny muted">{{ row.address }}</div>
        </template>
      </el-table-column>
      <el-table-column label="盒数" width="80" align="right">
        <template #default="{ row }"><span class="mono">{{ row.quantity }}</span></template>
      </el-table-column>
      <el-table-column label="金额" width="110" align="right">
        <template #default="{ row }"><span class="mono">¥{{ money(row.amount) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="tagCls(row.status)"><span class="dot" />{{ dictText(ORDER_STATUS, row.status) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="快递单号" min-width="140">
        <template #default="{ row }"><span class="mono tiny">{{ row.expressNo || '—' }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="110" align="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="openShip(row)">发货</el-button>
          <span v-else class="tiny muted">—</span>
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

    <el-dialog v-model="dialog" title="登记发货" width="500px">
      <div class="info-row"><span class="k">订单号</span><span class="v mono">{{ current && current.orderNo }}</span></div>
      <div class="info-row"><span class="k">系列</span><span class="v">{{ current && current.seriesName }}</span></div>
      <div class="info-row">
        <span class="k">收货人</span>
        <span class="v">{{ current && current.receiver }} · {{ current && current.phone }}</span>
      </div>
      <div class="info-row"><span class="k">收货地址</span><span class="v">{{ current && current.address }}</span></div>
      <el-form label-width="90px" style="margin-top: 14px">
        <el-form-item label="快递单号">
          <el-input v-model="form.expressNo" placeholder="请输入快递单号" maxlength="40" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { shipments, shipOrder } from '@/api'
import { ORDER_STATUS, dictText, money } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dialog = ref(false)
const current = ref(null)
const query = reactive({ status: null, keyword: '', page: 1, size: 10 })
const form = reactive({ expressNo: '' })

function tagCls(status) {
  const t = ORDER_STATUS[status] ? ORDER_STATUS[status].type : 'info'
  return t === 'success' ? 'ok' : t === 'warning' ? 'warn' : t === 'danger' ? 'danger' : ''
}

async function reload() {
  loading.value = true
  try {
    const data = await shipments(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openShip(row) {
  current.value = row
  form.expressNo = ''
  dialog.value = true
}

async function submit() {
  const no = form.expressNo.trim()
  if (!no) {
    ElMessage.warning('请填写快递单号')
    return
  }
  await shipOrder(current.value.id, no)
  ElMessage.success('已发货，玩家端状态已同步')
  dialog.value = false
  reload()
}

onMounted(() => {
  query.status = 0
  reload()
})
</script>
