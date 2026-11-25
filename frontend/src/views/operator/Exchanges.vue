<template>
  <div class="card">
    <div class="card-head">
      <h3>兑换审核</h3>
      <div class="row">
        <el-select v-model="query.status" class="filter-select" placeholder="全部状态" clearable>
          <el-option label="待处理" :value="0" />
          <el-option label="已完成" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <el-select v-model="query.exchangeType" class="filter-select" placeholder="全部类型" clearable>
          <el-option label="换积分" :value="1" />
          <el-option label="换指定款" :value="2" />
        </el-select>
        <el-button type="primary" @click="reload">查询</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="玩家" width="110">
        <template #default="{ row }">{{ row.playerName }}</template>
      </el-table-column>
      <el-table-column label="系列" min-width="140">
        <template #default="{ row }">{{ row.seriesName }}</template>
      </el-table-column>
      <el-table-column label="重复款" min-width="150">
        <template #default="{ row }">
          <div class="row">
            <span class="tag" :class="RARITY[row.rarity] ? RARITY[row.rarity].cls : ''">
              {{ row.sourceName }}
            </span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="兑换方式" width="130">
        <template #default="{ row }">
          <span class="tag" :class="row.exchangeType === 1 ? '' : 'warn'">{{ EXCHANGE_TYPE[row.exchangeType] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="兑换内容" min-width="150">
        <template #default="{ row }">
          <span v-if="row.exchangeType === 1" class="mono">{{ row.points }} 积分</span>
          <span v-else>→ {{ row.targetName || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <span class="tag" :class="statusCls(row.status)"><span class="dot" />{{ EXCHANGE_STATUS[row.status].text }}</span>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" min-width="150">
        <template #default="{ row }"><span class="tiny mono">{{ formatTime(row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button link type="primary" @click="audit(row, 1)">通过</el-button>
            <el-button link type="danger" @click="audit(row, 2)">驳回</el-button>
          </template>
          <span v-else class="tiny muted">{{ row.remark || '—' }}</span>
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

    <el-dialog v-model="dialog" :title="auditForm.status === 1 ? '通过兑换申请' : '驳回兑换申请'" width="520px">
      <div class="card-body" style="padding: 0 0 12px">
        <div class="info-row"><span class="k">玩家</span><span class="v">{{ auditForm.row && auditForm.row.playerName }}</span></div>
        <div class="info-row"><span class="k">重复款</span><span class="v">{{ auditForm.row && auditForm.row.sourceName }}</span></div>
        <div class="info-row">
          <span class="k">兑换内容</span>
          <span class="v">
            {{ auditForm.row && auditForm.row.exchangeType === 1
              ? auditForm.row.points + ' 积分'
              : '换指定款 → ' + (auditForm.row && auditForm.row.targetName) }}
          </span>
        </div>
      </div>
      <el-input
        v-model="auditForm.remark"
        type="textarea"
        :rows="3"
        :placeholder="auditForm.status === 1 ? '审核意见（选填）' : '请填写驳回原因'"
      />
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { operatorExchanges, auditExchange } from '@/api'
import { formatTime, EXCHANGE_STATUS, EXCHANGE_TYPE, RARITY } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dialog = ref(false)
const query = reactive({ status: null, exchangeType: null, page: 1, size: 10 })
const auditForm = reactive({ status: 1, remark: '', row: null })

function statusCls(status) {
  return { 0: 'warn', 1: 'ok', 2: 'danger' }[status] || ''
}

async function reload() {
  loading.value = true
  try {
    const data = await operatorExchanges(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function audit(row, status) {
  auditForm.status = status
  auditForm.remark = status === 1 ? '核实为重复款，已按规则处理' : ''
  auditForm.row = row
  dialog.value = true
}

async function submitAudit() {
  if (auditForm.status === 2 && !auditForm.remark) {
    ElMessage.warning('驳回需要填写原因')
    return
  }
  try {
    await auditExchange(auditForm.row.id, { status: auditForm.status, remark: auditForm.remark })
    ElMessage.success(auditForm.status === 1 ? '已通过，库存与积分已同步' : '已驳回')
    dialog.value = false
    reload()
  } catch (e) {
    /* request.js 已提示 */
  }
}

onMounted(reload)
</script>
