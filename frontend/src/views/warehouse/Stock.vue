<template>
  <div class="card">
    <div class="card-head">
      <h3>款式库存</h3>
      <div class="row">
        <el-select v-model="query.seriesId" class="filter-select" placeholder="全部系列" clearable>
          <el-option v-for="s in seriesOptions" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="query.waterLevel" class="filter-select" placeholder="全部水位" clearable>
          <el-option label="库存告警" value="warning" />
          <el-option label="已售罄" value="soldout" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索款式名" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="款式" min-width="230">
        <template #default="{ row }">
          <div class="row">
            <img class="tb-img" :src="row.image" :alt="row.name" />
            <div>
              <div>{{ row.name }}</div>
              <div class="tiny muted">{{ row.seriesName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="当前库存" width="120" align="right">
        <template #default="{ row }">
          <span class="mono" :style="{ color: row.stock === 0 ? '#F0455F' : row.stock <= row.safeStock ? '#B77A12' : '#2B2542' }">
            {{ row.stock }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="安全水位" width="110" align="right">
        <template #default="{ row }"><span class="mono">{{ row.safeStock }}</span></template>
      </el-table-column>
      <el-table-column label="水位" min-width="150">
        <template #default="{ row }">
          <div class="pbar" style="max-width: 120px">
            <i :style="{ width: Math.min(100, (row.stock / Math.max(row.safeStock * 3, 1)) * 100) + '%',
                        background: row.stock === 0 ? '#F0455F' : row.stock <= row.safeStock ? '#FFB020' : '#22B07D' }" />
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="level(row).cls"><span class="dot" />{{ level(row).text }}</span>
        </template>
      </el-table-column>
      <el-table-column label="最后同步" min-width="150">
        <template #default="{ row }"><span class="tiny mono">{{ formatTime(row.updateTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="170" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openSync(row)">同步库存</el-button>
          <el-button link type="primary" @click="openReplenish(row)">补货</el-button>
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

    <el-dialog v-model="syncDialog" title="同步库存" width="480px">
      <div class="info-row"><span class="k">款式</span><span class="v">{{ current && current.name }}</span></div>
      <div class="info-row"><span class="k">系列</span><span class="v">{{ current && current.seriesName }}</span></div>
      <el-form label-width="90px" style="margin-top: 14px">
        <el-form-item label="实际库存">
          <el-input-number v-model="syncForm.stock" :min="0" :step="10" style="width: 180px" />
        </el-form-item>
        <el-form-item label="安全水位">
          <el-input-number v-model="syncForm.safeStock" :min="0" :step="5" style="width: 180px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="syncDialog = false">取消</el-button>
        <el-button type="primary" @click="doSync">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="repDialog" title="补货入库" width="460px">
      <div class="info-row"><span class="k">款式</span><span class="v">{{ current && current.name }}</span></div>
      <div class="info-row"><span class="k">当前库存</span><span class="v mono">{{ current && current.stock }}</span></div>
      <el-form label-width="90px" style="margin-top: 14px">
        <el-form-item label="补货数量">
          <el-input-number v-model="repForm.quantity" :min="1" :step="10" style="width: 180px" />
          <span class="tiny muted" style="margin-left: 10px">累加到现有库存</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repDialog = false">取消</el-button>
        <el-button type="primary" @click="doReplenish">确认入库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { warehouseStock, warehouseSeries, syncStock, replenishStock } from '@/api'
import { formatTime } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const seriesOptions = ref([])
const current = ref(null)
const syncDialog = ref(false)
const repDialog = ref(false)
const query = reactive({ seriesId: null, waterLevel: null, keyword: '', page: 1, size: 10 })
const syncForm = reactive({ stock: 0, safeStock: 20 })
const repForm = reactive({ quantity: 50 })

function level(row) {
  if (row.stock <= 0) return { text: '售罄', cls: 'danger' }
  if (row.stock <= row.safeStock) return { text: '告警', cls: 'warn' }
  return { text: '充足', cls: 'ok' }
}

async function reload() {
  loading.value = true
  try {
    const data = await warehouseStock(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openSync(row) {
  current.value = row
  syncForm.stock = row.stock
  syncForm.safeStock = row.safeStock
  syncDialog.value = true
}

function openReplenish(row) {
  current.value = row
  repForm.quantity = Math.max(20, row.safeStock - row.stock)
  repDialog.value = true
}

async function doSync() {
  await syncStock(current.value.id, { ...syncForm })
  ElMessage.success('库存已同步')
  syncDialog.value = false
  reload()
}

async function doReplenish() {
  await replenishStock(current.value.id, repForm.quantity)
  ElMessage.success('补货入库完成，系列如已售罄将自动恢复上架')
  repDialog.value = false
  reload()
}

onMounted(async () => {
  // 仓库端只关心系列名，走仓库自己的只读下拉接口，不跨角色调用运营接口
  seriesOptions.value = await warehouseSeries()
  reload()
})
</script>
