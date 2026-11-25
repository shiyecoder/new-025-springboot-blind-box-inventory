<template>
  <div ref="el" class="chart" :style="style" />
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

/**
 * ECharts 轻封装：统一 init / setOption / resize / dispose
 * 看板整页不滚动，图表高度由父容器决定，因此监听容器尺寸变化
 */
const props = defineProps({
  option: { type: Object, default: () => ({}) },
  height: { type: String, default: '' }
})

const el = ref(null)
let chart = null
let observer = null

const style = props.height ? { height: props.height } : {}

function render() {
  if (!el.value) return
  if (!chart) chart = echarts.init(el.value)
  chart.setOption(props.option || {}, true)
}

onMounted(() => {
  render()
  // 容器尺寸变化（侧栏收起、窗口缩放）时重绘，避免图表拉伸变形
  observer = new ResizeObserver(() => chart && chart.resize())
  observer.observe(el.value)
})

watch(
  () => props.option,
  async () => {
    await nextTick()
    render()
  },
  { deep: true }
)

onBeforeUnmount(() => {
  if (observer) observer.disconnect()
  if (chart) chart.dispose()
  chart = null
})
</script>
