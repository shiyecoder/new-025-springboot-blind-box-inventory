<template>
  <div class="dash">
    <div class="kpis">
      <div class="kpi">
        <div class="t">在售系列</div>
        <div class="v">{{ kpi.seriesOnSale || 0 }}<span>个</span></div>
        <div class="ic"><el-icon><Box /></el-icon></div>
      </div>
      <div class="kpi ok">
        <div class="t">今日抽盒</div>
        <div class="v">{{ kpi.todayDraw || 0 }}<span>盒</span></div>
        <div class="ic"><el-icon><TrendCharts /></el-icon></div>
      </div>
      <div class="kpi">
        <div class="t">累计抽盒</div>
        <div class="v">{{ kpi.totalDraw || 0 }}<span>盒</span></div>
        <div class="ic"><el-icon><DataLine /></el-icon></div>
      </div>
      <div class="kpi warn">
        <div class="t">待审兑换</div>
        <div class="v">{{ kpi.pendingExchange || 0 }}<span>单</span></div>
        <div class="ic"><el-icon><Refresh /></el-icon></div>
      </div>
      <div class="kpi danger">
        <div class="t">概率不合规</div>
        <div class="v">{{ kpi.probabilityIssues || 0 }}<span>系列</span></div>
        <div class="ic"><el-icon><Warning /></el-icon></div>
      </div>
    </div>

    <div class="charts">
      <div class="card">
        <div class="card-head"><h3 class="t13">近 30 天抽盒量</h3><span class="tiny muted">盒</span></div>
        <div class="card-body"><EChart :option="dailyOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">系列库存水位</h3><span class="tiny muted">件</span></div>
        <div class="card-body"><EChart :option="stockOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">稀有度配置权重</h3><span class="tiny muted">平均 ‰</span></div>
        <div class="card-body"><EChart :option="weightOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">热门款式 TOP</h3><span class="tiny muted">抽中次数</span></div>
        <div class="card-body"><EChart :option="hotOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">兑换申请趋势</h3><span class="tiny muted">近 30 天</span></div>
        <div class="card-body"><EChart :option="exchangeOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">端盒订单状态</h3><span class="tiny muted">单</span></div>
        <div class="card-body"><EChart :option="orderOption" /></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Box, TrendCharts, DataLine, Refresh, Warning } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import { operatorBoard } from '@/api'

const kpi = ref({})
const charts = ref({})

const grid = { left: 8, right: 12, top: 18, bottom: 4, containLabel: true }

const dailyOption = computed(() => ({
  grid,
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: (charts.value.dailyTrend || []).map((r) => r.label),
    axisLine: { lineStyle: { color: '#EAE6F5' } },
    axisLabel: { color: '#7B7594', fontSize: 10, interval: 5 }
  },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
  series: [{
    type: 'line',
    smooth: true,
    symbol: 'none',
    data: (charts.value.dailyTrend || []).map((r) => r.value),
    lineStyle: { color: '#7A4DFF', width: 2 },
    areaStyle: { color: 'rgba(122,77,255,0.14)' }
  }]
}))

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
        itemStyle: { color: Number(r.value) < 300 ? '#FFB020' : '#7A4DFF', borderRadius: [6, 6, 0, 0] }
      }))
    }]
  }
})

const weightOption = computed(() => ({
  tooltip: { trigger: 'item' },
  color: ['#A78BFA', '#FFB020', '#FF5E9C'],
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#7B7594' } },
  series: [{
    type: 'pie',
    radius: ['46%', '68%'],
    center: ['50%', '44%'],
    // 环宽较窄，标签放在扇区内会压到环边，改为图例 + tooltip 说明
    label: { show: false },
    data: (charts.value.rarityWeight || []).map((r) => ({ name: r.label, value: r.value }))
  }]
}))

const hotOption = computed(() => {
  const rows = (charts.value.hotFigures || []).slice().reverse()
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
      itemStyle: { color: '#5C8DF6', borderRadius: [0, 5, 5, 0] }
    }]
  }
})

const exchangeOption = computed(() => ({
  grid,
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: (charts.value.exchangeTrend || []).map((r) => r.label),
    axisLine: { lineStyle: { color: '#EAE6F5' } },
    axisLabel: { color: '#7B7594', fontSize: 10, interval: 5 }
  },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
  series: [{
    type: 'line',
    smooth: true,
    symbol: 'none',
    data: (charts.value.exchangeTrend || []).map((r) => r.value),
    lineStyle: { color: '#FFB020', width: 2 },
    areaStyle: { color: 'rgba(255,176,32,0.16)' }
  }]
}))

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

onMounted(async () => {
  const data = await operatorBoard()
  kpi.value = data.kpi || {}
  charts.value = data.charts || {}
})
</script>
