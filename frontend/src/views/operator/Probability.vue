<template>
  <div>
    <div class="grid g4">
      <div class="kpi">
        <div class="t">配置概率合计</div>
        <div class="v">{{ data.probabilitySum ? Number(data.probabilitySum) : 0 }}<span>‰</span></div>
        <div class="ic"><el-icon><Odometer /></el-icon></div>
      </div>
      <div class="kpi ok">
        <div class="t">随机池款数</div>
        <div class="v">{{ data.poolCount || 0 }}<span>/ {{ data.figureCount || 0 }}</span></div>
        <div class="ic"><el-icon><Grid /></el-icon></div>
      </div>
      <div class="kpi">
        <div class="t">样本量</div>
        <div class="v">{{ data.sampleSize || 0 }}<span>抽</span></div>
        <div class="ic"><el-icon><DataLine /></el-icon></div>
      </div>
      <div class="kpi" :class="Number(data.maxDeviation) > 5 ? 'warn' : 'ok'">
        <div class="t">最大偏差</div>
        <div class="v">{{ Number(data.maxDeviation || 0).toFixed(2) }}<span>个百分点</span></div>
        <div class="ic"><el-icon><Warning /></el-icon></div>
      </div>
    </div>

    <div class="card" style="margin-top: 16px">
      <div class="card-head">
        <h3>{{ data.seriesName || '概率核对' }} · 理论 vs 实际</h3>
        <div class="row">
          <el-select v-model="seriesId" class="filter-select" @change="load">
            <el-option v-for="s in seriesOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </div>
      </div>

      <el-table :data="data.rows || []" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="款式" min-width="180" />
        <el-table-column label="稀有度" width="100">
          <template #default="{ row }">
            <span class="tag" :class="RARITY[row.rarity].cls"><span class="dot" />{{ RARITY[row.rarity].text }}</span>
          </template>
        </el-table-column>
        <el-table-column label="配置概率" width="120" align="right">
          <template #default="{ row }"><span class="mono">{{ permille(row.configured) }}</span></template>
        </el-table-column>
        <el-table-column label="归一化后" width="120" align="right">
          <template #default="{ row }">
            <span class="mono">{{ row.soldOut ? '已剔除' : percent(row.theory) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实际命中" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ row.hits }}</span></template>
        </el-table-column>
        <el-table-column label="实际占比" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ percent(row.actual) }}</span></template>
        </el-table-column>
        <el-table-column label="偏差" width="120" align="right">
          <template #default="{ row }">
            <span class="mono" :style="{ color: Number(row.deviation) > 3 ? '#F0455F' : '#22B07D' }">
              {{ Number(row.deviation).toFixed(2) }} pp
            </span>
          </template>
        </el-table-column>
        <el-table-column label="判定" width="110">
          <template #default="{ row }">
            <span class="tag" :class="row.soldOut ? '' : Number(row.deviation) > 3 ? 'warn' : 'ok'">
              {{ row.soldOut ? '不入池' : Number(row.deviation) > 3 ? '关注' : '偏差可控' }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager-wrap">
        <span class="tiny muted">共 {{ (data.rows || []).length }} 条</span>
      </div>
    </div>

    <div class="card">
      <div class="card-body small muted" style="line-height: 24px">
        <b style="color: var(--text)">核对口径：</b>
        「归一化后」= 配置概率 ÷ 随机池概率合计（售罄款已剔除）× 100，与实际占比对比，偏差 ≤ 3 个百分点视为正常波动。
        抽盒记录里保存的是<b>归一化后</b>的概率快照，因此事后复算不会因为运营后续改概率而对不上账。
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Odometer, Grid, DataLine, Warning } from '@element-plus/icons-vue'
import { operatorSeries, operatorProbability } from '@/api'
import { permille, percent, RARITY } from '@/utils/format'

const route = useRoute()
const loading = ref(false)
const data = ref({})
const seriesOptions = ref([])
const seriesId = ref(null)

async function load() {
  if (!seriesId.value) return
  loading.value = true
  try {
    data.value = await operatorProbability(seriesId.value)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const res = await operatorSeries({ page: 1, size: 100 })
  seriesOptions.value = res.records || []
  // 默认选样本量最大的系列：小样本下理论/实际偏差没有参考价值
  const richest = [...seriesOptions.value].sort((a, b) => (b.drawCount || 0) - (a.drawCount || 0))[0]
  seriesId.value = Number(route.query.seriesId) || (richest && richest.id) || null
  await load()
})
</script>
