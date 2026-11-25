<template>
  <div class="wrap" style="padding-top: 22px">
    <div class="card" style="margin-top: 0">
      <div class="card-head tall">
        <div>
          <h3>重复款兑换</h3>
          <p class="tiny muted" style="margin-top: 4px">
            同一系列同款抽到 2 次以上即视为重复款，可换积分或换同系列普通款。提交后由运营审核，通过后自动变更库存。
          </p>
        </div>
        <div class="row">
          <span class="tag"><span class="dot" />可兑换 {{ list.length }} 款</span>
          <el-button :icon="Refresh" @click="reload">刷新</el-button>
        </div>
      </div>

      <div class="card-body" v-loading="loading">
        <div v-if="list.length" class="dup-grid">
          <div v-for="d in list" :key="d.id" class="dup-card">
            <img class="dup-img" :src="d.figureImage" :alt="d.figureName" />
            <div style="flex: 1; min-width: 0">
              <div class="between">
                <span class="small" style="font-weight: 600">{{ d.figureName }}</span>
                <span class="tag" :class="rarityClass(d.rarity)">{{ dictText(RARITY, d.rarity) }}</span>
              </div>
              <div class="tiny muted" style="margin-top: 3px">
                {{ d.seriesName }} · 抽于 {{ formatDate(d.drawTime) }}
              </div>
              <div class="tiny" style="margin-top: 6px; color: #B77A12">
                可换 {{ pointsOf(d.rarity) }} 积分，或兑换同系列普通款
              </div>
            </div>
            <el-button type="primary" plain @click="openExchange(d)">兑换</el-button>
          </div>
        </div>
        <el-empty
          v-else-if="!loading"
          description="暂无重复款，抽到同款第 2 次后会出现在这里"
          :image-size="96"
        />
      </div>
    </div>

    <div class="card">
      <div class="card-head">
        <h3 class="t13">我的兑换申请</h3>
        <div class="row">
          <el-select v-model="status" class="mini-select" placeholder="全部状态" clearable @change="loadExchanges">
            <el-option label="待处理" :value="0" />
            <el-option label="已完成" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </div>
      </div>
      <el-table :data="exchanges" v-loading="exLoading" style="width: 100%">
        <el-table-column label="申请编号" width="100">
          <template #default="{ row }"><span class="mono small">#{{ row.id }}</span></template>
        </el-table-column>
        <el-table-column label="系列" min-width="150" prop="seriesName" />
        <el-table-column label="原款" min-width="150">
          <template #default="{ row }">
            <span>{{ row.sourceName }}</span>
            <span class="tag" :class="rarityClass(row.rarity)" style="margin-left: 8px">
              {{ dictText(RARITY, row.rarity) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="兑换方式" width="120">
          <template #default="{ row }">
            <span>{{ EXCHANGE_TYPE[row.exchangeType] || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="目标款" min-width="130">
          <template #default="{ row }">{{ row.targetName || '—' }}</template>
        </el-table-column>
        <el-table-column label="积分" width="90" align="right">
          <template #default="{ row }">
            <span class="mono">{{ row.points ? '+' + row.points : '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="exCls(row.status)">
              <span class="dot" />{{ dictText(EXCHANGE_STATUS, row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" min-width="150">
          <template #default="{ row }"><span class="tiny mono">{{ formatTime(row.createTime) }}</span></template>
        </el-table-column>
        <el-table-column label="审核备注" min-width="150">
          <template #default="{ row }"><span class="tiny muted">{{ row.remark || '—' }}</span></template>
        </el-table-column>
      </el-table>
      <div class="pager-wrap">
        <span class="tiny muted">共 {{ exTotal }} 条</span>
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50]"
          :total="exTotal"
          layout="sizes, prev, pager, next"
          @change="loadExchanges"
        />
      </div>
    </div>

    <el-dialog v-model="dialog" title="提交兑换" width="520px">
      <div class="info-row"><span class="k">重复款</span><span class="v">{{ current && current.figureName }}</span></div>
      <div class="info-row"><span class="k">所属系列</span><span class="v">{{ current && current.seriesName }}</span></div>
      <div class="info-row">
        <span class="k">稀有度</span>
        <span class="v">{{ current ? dictText(RARITY, current.rarity) : '—' }}</span>
      </div>

      <el-radio-group v-model="form.exchangeType" style="margin: 14px 0 6px; display: flex; gap: 10px">
        <el-radio-button :value="1">换积分（+{{ current ? pointsOf(current.rarity) : 0 }}）</el-radio-button>
        <el-radio-button :value="2">换同系列普通款</el-radio-button>
      </el-radio-group>

      <el-form v-if="form.exchangeType === 2" label-width="90px">
        <el-form-item label="目标款式">
          <el-select v-model="form.targetFigure" placeholder="请选择普通款" style="width: 100%">
            <el-option
              v-for="f in targets"
              :key="f.id"
              :label="`${f.name}（库存 ${f.stock}）`"
              :value="f.id"
              :disabled="f.stock <= 0"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <p class="tiny muted" style="margin-top: 10px">
        兑换申请提交后由运营审核，审核通过才会扣减库存并累计积分。
      </p>

      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { doExchange, duplicates, getFigures, playerExchanges } from '@/api'
import {
  EXCHANGE_STATUS, EXCHANGE_TYPE, RARITY, dictText, formatDate, formatTime, rarityClass
} from '@/utils/format'

const loading = ref(false)
const exLoading = ref(false)
const list = ref([])
const exchanges = ref([])
const exTotal = ref(0)
const status = ref(null)
const page = ref(1)
const size = ref(10)
const dialog = ref(false)
const current = ref(null)
const targets = ref([])
const form = reactive({ exchangeType: 1, targetFigure: null })

function pointsOf(rarity) {
  if (rarity === 3) return 300
  if (rarity === 2) return 90
  return 30
}

function exCls(s) {
  const t = EXCHANGE_STATUS[s] ? EXCHANGE_STATUS[s].type : 'info'
  return t === 'success' ? 'ok' : t === 'warning' ? 'warn' : t === 'danger' ? 'danger' : ''
}

async function reload() {
  loading.value = true
  try {
    list.value = await duplicates()
  } finally {
    loading.value = false
  }
}

async function loadExchanges() {
  exLoading.value = true
  try {
    const data = await playerExchanges({ status: status.value, page: page.value, size: size.value })
    exchanges.value = data.records || []
    exTotal.value = data.total || 0
  } finally {
    exLoading.value = false
  }
}

async function openExchange(row) {
  current.value = row
  form.exchangeType = 1
  form.targetFigure = null
  targets.value = (await getFigures(row.seriesId)).filter((f) => f.rarity === 1)
  dialog.value = true
}

async function submit() {
  if (form.exchangeType === 2 && !form.targetFigure) {
    ElMessage.warning('请选择要兑换的款式')
    return
  }
  await doExchange({
    drawId: current.value.id,
    exchangeType: form.exchangeType,
    targetFigure: form.exchangeType === 2 ? form.targetFigure : null
  })
  ElMessage.success('兑换申请已提交，等待运营审核')
  dialog.value = false
  reload()
  loadExchanges()
}

onMounted(() => {
  reload()
  loadExchanges()
})
</script>

<style scoped>
.mini-select {
  width: 140px;
}
.dup-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.dup-card {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid var(--line);
  border-radius: 13px;
  padding: 11px 14px;
  background: linear-gradient(180deg, #fcfbff, #fff);
}
.dup-img {
  width: 54px;
  height: 54px;
  border-radius: 11px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f2eefa;
}
</style>
