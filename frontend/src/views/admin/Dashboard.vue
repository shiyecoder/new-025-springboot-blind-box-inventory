<template>
  <div class="dash">
    <div class="kpis">
      <div class="kpi">
        <div class="t">注册玩家</div>
        <div class="v">{{ kpi.playerCount || 0 }}<span>人</span></div>
        <div class="ic"><el-icon><User /></el-icon></div>
      </div>
      <div class="kpi ok">
        <div class="t">今日抽盒</div>
        <div class="v">{{ kpi.todayDraw || 0 }}<span>盒</span></div>
        <div class="ic"><el-icon><Box /></el-icon></div>
      </div>
      <div class="kpi">
        <div class="t">累计抽盒</div>
        <div class="v">{{ kpi.totalDraw || 0 }}<span>盒</span></div>
        <div class="ic"><el-icon><TrendCharts /></el-icon></div>
      </div>
      <div class="kpi warn">
        <div class="t">库存告警款</div>
        <div class="v">{{ kpi.warning || 0 }}<span>款</span></div>
        <div class="ic"><el-icon><Coin /></el-icon></div>
      </div>
      <div class="kpi danger">
        <div class="t">待发货订单</div>
        <div class="v">{{ kpi.pendingShip || 0 }}<span>单</span></div>
        <div class="ic"><el-icon><Van /></el-icon></div>
      </div>
    </div>

    <div class="charts">
      <div class="card">
        <div class="card-head"><h3 class="t13">近 6 个月抽盒趋势</h3><span class="tiny muted">盒</span></div>
        <div class="card-body"><EChart :option="trendOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">系列销量 TOP</h3><span class="tiny muted">按抽盒条数</span></div>
        <div class="card-body"><EChart :option="salesOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">稀有度分布</h3><span class="tiny muted">实际抽中</span></div>
        <div class="card-body"><EChart :option="rarityOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">各系列库存水位</h3><span class="tiny muted">件</span></div>
        <div class="card-body"><EChart :option="stockOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">兑换类型占比</h3><span class="tiny muted">申请数</span></div>
        <div class="card-body"><EChart :option="exchangeOption" /></div>
      </div>
      <div class="card">
        <div class="card-head"><h3 class="t13">单抽 vs 端盒</h3><span class="tiny muted">抽盒记录</span></div>
        <div class="card-body"><EChart :option="drawTypeOption" /></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { User, Box, TrendCharts, Coin, Van } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import { adminDashboard } from '@/api'

const kpi = ref({})
const charts = ref({})

const PALETTE = ['#7A4DFF', '#A78BFA', '#FFB020', '#FF5E9C', '#22B07D', '#5C8DF6']

const axisStyle = {
  grid: { left: 8, right: 12, top: 18, bottom: 4, containLabel: true },
  tooltip: { trigger: 'axis' }
}

const trendOption = computed(() => ({
  ...axisStyle,
  xAxis: {
    type: 'category',
    data: (charts.value.monthlyTrend || []).map((r) => r.label),
    axisLine: { lineStyle: { color: '#EAE6F5' } },
    axisLabel: { color: '#7B7594', fontSize: 11 }
  },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
  series: [{
    type: 'line',
    smooth: true,
    symbolSize: 6,
    data: (charts.value.monthlyTrend || []).map((r) => r.value),
    itemStyle: { color: '#7A4DFF' },
    areaStyle: { color: 'rgba(122,77,255,0.12)' }
  }]
}))

const salesOption = computed(() => {
  const rows = (charts.value.salesRank || []).slice().reverse()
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
      data: rows.map((r) => r.value),
      barWidth: 12,
      itemStyle: { color: '#A78BFA', borderRadius: [0, 6, 6, 0] }
    }]
  }
})

const rarityOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#7B7594' } },
  color: ['#A78BFA', '#FFB020', '#FF5E9C'],
  series: [{
    type: 'pie',
    radius: ['48%', '70%'],
    center: ['50%', '44%'],
    label: { show: false },
    data: (charts.value.rarityDistribution || []).map((r) => ({ name: r.label, value: r.value }))
  }]
}))

const stockOption = computed(() => ({
  grid: { left: 8, right: 12, top: 18, bottom: 4, containLabel: true },
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: (charts.value.stockBySeries || []).map((r) => r.label),
    axisLine: { lineStyle: { color: '#EAE6F5' } },
    axisLabel: { color: '#7B7594', fontSize: 10, interval: 0, rotate: 30 }
  },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F2EEFA' } }, axisLabel: { color: '#7B7594', fontSize: 11 } },
  series: [{
    type: 'bar',
    barWidth: 14,
    data: (charts.value.stockBySeries || []).map((r) => r.value),
    itemStyle: { color: '#7A4DFF', borderRadius: [6, 6, 0, 0] }
  }]
}))

const exchangeOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#7B7594' } },
  color: ['#FFB020', '#5C8DF6'],
  series: [{
    type: 'pie',
    radius: '62%',
    center: ['50%', '44%'],
    label: { position: 'inside', fontSize: 11, color: '#fff', textBorderColor: 'rgba(0,0,0,0.28)', textBorderWidth: 2, formatter: '{d}%' },
    labelLayout: { hideOverlap: true },
    data: (charts.value.exchangeType || []).map((r) => ({ name: r.label, value: r.value }))
  }]
}))

const drawTypeOption = computed(() => {
  const rows = charts.value.drawType || []
  const total = rows.reduce((s, r) => s + Number(r.value), 0) || 1
  return {
    tooltip: { trigger: 'item' },
    color: PALETTE,
    legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#7B7594' } },
    series: [{
      type: 'pie',
      radius: ['58%', '78%'],
      center: ['50%', '44%'],
      label: {
        show: true,
        position: 'center',
        formatter: `{a|${total}}\n{b|总抽盒}`,
        rich: { a: { fontSize: 20, fontWeight: 600, color: '#1E1B30' }, b: { fontSize: 11, color: '#7B7594' } }
      },
      data: rows.map((r) => ({ name: r.label, value: r.value }))
    }]
  }
})

onMounted(async () => {
  const data = await adminDashboard()
  kpi.value = data.kpi || {}
  charts.value = data.charts || {}
})
</script>
