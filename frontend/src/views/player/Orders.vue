<template>
  <div class="wrap" style="padding-top: 22px">
    <div class="card" style="margin-top: 0">
      <div class="card-head tall">
        <div>
          <h3>我的端盒</h3>
          <p class="tiny muted" style="margin-top: 4px">
            端盒为实物发货，仓库登记快递单号后状态变为「已发货」，收到后请点击确认收货。
          </p>
        </div>
        <div class="row">
          <el-select v-model="query.status" class="mini-select" placeholder="全部状态" clearable @change="reload">
            <el-option label="待发货" :value="0" />
            <el-option label="已发货" :value="1" />
            <el-option label="已签收" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </div>
      </div>

      <div class="card-body" v-loading="loading">
        <div v-if="rows.length" class="ord-list">
          <div v-for="o in rows" :key="o.id" class="ord">
            <div class="ord-top">
              <span class="mono tiny muted">{{ o.orderNo }}</span>
              <span class="tag" :class="statusCls(o.status)"><span class="dot" />{{ dictText(ORDER_STATUS, o.status) }}</span>
            </div>
            <div class="ord-body">
              <img class="ord-img" :src="o.cover" :alt="o.seriesName" />
              <div style="flex: 1; min-width: 0">
                <div style="font-size: 14px; font-weight: 600">{{ o.seriesName }} · 端盒</div>
                <div class="tiny muted" style="margin-top: 4px">
                  {{ o.quantity }} 款不重复 · 共 ¥{{ money(o.amount) }}
                </div>
                <div class="tiny muted" style="margin-top: 4px">
                  收货：{{ o.receiver }} {{ o.phone }} · {{ o.address }}
                </div>
                <div class="tiny" style="margin-top: 6px">
                  <span class="muted">快递单号：</span>
                  <span class="mono">{{ o.expressNo || '仓库尚未发货' }}</span>
                </div>
              </div>
              <div class="ord-right">
                <div class="tiny mono muted">下单 {{ formatMinute(o.createTime) }}</div>
                <div v-if="o.shipTime" class="tiny mono muted">发货 {{ formatMinute(o.shipTime) }}</div>
                <div class="row" style="margin-top: 10px; justify-content: flex-end">
                  <el-button
                    v-if="o.status === 0"
                    size="small"
                    @click="onCancel(o)"
                  >取消订单</el-button>
                  <el-button
                    v-if="o.status === 1"
                    size="small"
                    type="primary"
                    @click="onConfirm(o)"
                  >确认收货</el-button>
                  <router-link
                    v-if="o.status === 2 || o.status === 1"
                    :to="`/player/series/${o.seriesId}`"
                    class="tiny"
                    style="color: var(--primary)"
                  >查看系列</router-link>
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else-if="!loading" description="还没有端盒订单，去系列详情页购买" :image-size="96" />
      </div>

      <div class="pager-wrap">
        <span class="tiny muted">共 {{ total }} 单</span>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, confirmOrder, playerOrders } from '@/api'
import { ORDER_STATUS, dictText, formatMinute, money } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ status: null, page: 1, size: 10 })

function statusCls(s) {
  const t = ORDER_STATUS[s] ? ORDER_STATUS[s].type : 'info'
  return t === 'success' ? 'ok' : t === 'warning' ? 'warn' : t === 'danger' ? 'danger' : ''
}

async function reload() {
  loading.value = true
  try {
    const data = await playerOrders(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function onConfirm(o) {
  try {
    await ElMessageBox.confirm(`确认已收到「${o.seriesName}」端盒？`, '确认收货', { type: 'info' })
  } catch (e) {
    return
  }
  await confirmOrder(o.id)
  ElMessage.success('已确认收货')
  reload()
}

async function onCancel(o) {
  try {
    await ElMessageBox.confirm('取消后订单不可恢复，库存由仓库人工回补。确认取消？', '取消订单', {
      type: 'warning'
    })
  } catch (e) {
    return
  }
  await cancelOrder(o.id)
  ElMessage.success('订单已取消')
  reload()
}

onMounted(reload)
</script>

<style scoped>
.mini-select {
  width: 140px;
}
.ord-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.ord {
  border: 1px solid var(--line);
  border-radius: 14px;
  overflow: hidden;
}
.ord-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 14px;
  background: #faf9fe;
  border-bottom: 1px solid #f2eefa;
}
.ord-body {
  display: flex;
  gap: 14px;
  padding: 14px;
  align-items: flex-start;
}
.ord-img {
  width: 84px;
  height: 84px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f2eefa;
}
.ord-right {
  text-align: right;
  flex-shrink: 0;
  min-width: 150px;
}
</style>
