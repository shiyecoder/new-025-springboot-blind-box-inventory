<template>
  <div class="dash">
    <div class="kpis">
      <div class="kpi">
        <div class="t">在库总件数</div>
        <div class="v">{{ kpi.totalStock || 0 }}<span>件</span></div>
        <div class="ic"><el-icon><Coin /></el-icon></div>
      </div>
      <div class="kpi warn">
        <div class="t">库存告警</div>
        <div class="v">{{ kpi.warningCount || 0 }}<span>款</span></div>
        <div class="ic"><el-icon><Bell /></el-icon></div>
      </div>
      <div class="kpi danger">
        <div class="t">已售罄</div>
        <div class="v">{{ kpi.soldOut || 0 }}<span>款</span></div>
        <div class="ic"><el-icon><Box /></el-icon></div>
      </div>
      <div class="kpi warn">
        <div class="t">待发货</div>
        <div class="v">{{ kpi.pendingShip || 0 }}<span>单</span></div>
        <div class="ic"><el-icon><Van /></el-icon></div>
      </div>
      <div class="kpi ok">
        <div class="t">今日出库</div>
        <div class="v">{{ kpi.todayShip || 0 }}<span>单</span></div>
        <div class="ic"><el-icon><Van /></el-icon></div>
      </div>
    </div>

    <div class="charts" style="flex: 1.1">
      <div class="card">
        <div class="card-head"><h3 class="t13">各系列库存水位</h3><span class="tiny muted">件</span></div>
        <div class="card-body"><EChart :option="stockOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">端盒订单状态</h3><span class="tiny muted">单</span></div>
        <div class="card-body"><EChart :option="orderOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">热门款式出库</h3><span class="tiny muted">抽中次数</span></div>
        <div class="card-body"><EChart :option="hotOption" /></div>
      </div>
    </div>

    <div class="card" style="flex: 1; min-height: 0; display: flex; flex-direction: column">
      <div class="card-head" style="height: 44px">
        <h3 class="t13">补货清单（库存 ≤ 安全水位）</h3>
        <router-link to="/warehouse/replenish" class="tiny" style="color: var(--primary)">前往补货 →</router-link>
      </div>
      <div style="flex: 1; min-height: 0; overflow: auto">
        <el-table :data="lowStock" size="small" style="width: 100%">
          <el-table-column prop="seriesName" label="系列" min-width="130" />
          <el-table-column prop="name" label="款式" min-width="140" />
          <el-table-column label="当前库存" width="100" align="right">
            <template #default="{ row }"><span class="mono">{{ row.stock }}</span></template>
          </el-table-column>
          <el-table-column label="安全水位" width="100" align="right">
            <template #default="{ row }"><span class="mono">{{ row.safeStock }}</span></template>
          </el-table-column>
          <el-table-column label="缺口" width="90" align="right">
            <template #default="{ row }">
              <span class="mono" style="color: #F0455F">{{ row.safeStock - row.stock }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span class="tag" :class="row.stock > 0 ? 'warn' : 'danger'">{{ row.stock > 0 ? '告警' : '售罄' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Coin, Bell, Box, Van } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import { warehouseBoard, replenishList } from '@/api'

const kpi = ref({})
const charts = ref({})
const lowStock = ref([])

const grid = { left: 8, right: 12, top: 18, bottom: 4, containLabel: true }

const stockOption = computed(() => {
  const rows = charts.value.stockBySeries || []
  return {
    grid,
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: rows.map((r) => r.label),
      axisLine: { lineStyle: { color: '#EAE6F5' } },
      axisLabel: { color: '#7B7594', fontSize: 10, interval: 0, rotate: 30 }
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
    series: [{
      type: 'bar',
      barWidth: 14,
      data: rows.map((r) => ({
        value: r.value,
        itemStyle: { color: Number(r.value) < 300 ? '#FFB020' : '#2FBF9C', borderRadius: [6, 6, 0, 0] }
      }))
    }]
  }
})

const orderOption = computed(() => ({
  tooltip: { trigger: 'item' },
  color: ['#FFB020', '#5C8DF6', '#22B07D', '#D9D3EC'],
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#7B7594' } },
  series: [{
    type: 'pie',
    radius: '62%',
    center: ['50%', '44%'],
    label: { position: 'inside', fontSize: 11, color: '#fff', textBorderColor: 'rgba(0,0,0,0.28)', textBorderWidth: 2, formatter: '{c}' },
    labelLayout: { hideOverlap: true },
    data: (charts.value.orderStatus || []).map((r) => ({ name: r.label, value: r.value }))
  }]
}))

const hotOption = computed(() => {
  const rows = (charts.value.hotFigures || []).slice(0, 6).reverse()
  return {
    grid: { left: 8, right: 18, top: 10, bottom: 4, containLabel: true },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
    yAxis: {
      type: 'category',
      data: rows.map((r) => r.name),
      axisLine: { lineStyle: { color: '#EAE6F5' } },
      axisLabel: { color: '#4A4363', fontSize: 11 }
    },
    series: [{
      type: 'bar',
      barWidth: 10,
      data: rows.map((r) => r.value),
      itemStyle: { color: '#2FBF9C', borderRadius: [0, 5, 5, 0] }
    }]
  }
})

onMounted(async () => {
  const data = await warehouseBoard()
  kpi.value = data.kpi || {}
  charts.value = data.charts || {}
  const list = await replenishList()
  lowStock.value = (list || []).slice(0, 8)
})
</script>
