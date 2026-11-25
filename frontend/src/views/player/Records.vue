<template>
  <div class="wrap" style="padding-top: 22px">
    <div class="card" style="margin-top: 0">
      <div class="card-head tall">
        <div>
          <h3>我的开盒记录</h3>
          <p class="tiny muted" style="margin-top: 4px">
            每条记录都保存了当时的概率快照，可随时核对该次抽取是否符合公示概率。
          </p>
        </div>
        <div class="row">
          <el-select v-model="query.seriesId" class="filter-select" placeholder="全部系列" clearable>
            <el-option v-for="s in seriesOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-select v-model="query.rarity" class="mini-select" placeholder="全部稀有度" clearable>
            <el-option label="普通" :value="1" />
            <el-option label="稀有" :value="2" />
            <el-option label="隐藏" :value="3" />
          </el-select>
          <el-select v-model="query.exchanged" class="mini-select" placeholder="兑换状态" clearable>
            <el-option label="未兑换" :value="0" />
            <el-option label="已兑换" :value="1" />
          </el-select>
          <el-button type="primary" @click="reload">查询</el-button>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="抽盒号" min-width="180">
          <template #default="{ row }"><span class="mono tiny">{{ row.drawNo }}</span></template>
        </el-table-column>
        <el-table-column label="款式" min-width="230">
          <template #default="{ row }">
            <div class="row">
              <img class="tb-img" :src="row.figureImage" :alt="row.figureName" />
              <div>
                <div>{{ row.figureName }}</div>
                <div class="tiny muted">{{ row.seriesName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="稀有度" width="100">
          <template #default="{ row }">
            <span class="tag" :class="rarityClass(row.rarity)"><span class="dot" />{{ dictText(RARITY, row.rarity) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="概率快照" width="120" align="right">
          <template #default="{ row }">
            <span class="mono" style="color: var(--primary)">{{ permille(row.probabilitySnapshot) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="重复" width="90">
          <template #default="{ row }">
            <span v-if="row.duplicate" class="tag warn"><span class="dot" />重复</span>
            <span v-else class="tiny muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="兑换" width="100">
          <template #default="{ row }">
            <span class="tag" :class="row.exchanged === 1 ? 'ok' : ''">
              <span class="dot" />{{ row.exchanged === 1 ? '已兑换' : '未兑换' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="100">
          <template #default="{ row }">
            <span class="tiny muted">{{ row.orderId ? '端盒' : '单抽' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="开盒时间" min-width="150">
          <template #default="{ row }"><span class="tiny mono">{{ formatTime(row.drawTime) }}</span></template>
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
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getSeriesList, playerRecords } from '@/api'
import { RARITY, dictText, formatTime, permille, rarityClass } from '@/utils/format'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const seriesOptions = ref([])
const query = reactive({ seriesId: null, rarity: null, exchanged: null, page: 1, size: 10 })

async function reload() {
  loading.value = true
  try {
    const data = await playerRecords(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const data = await getSeriesList({ page: 1, size: 100 })
  seriesOptions.value = data.records || []
  reload()
})
</script>

<style scoped>
.mini-select {
  width: 130px;
}
</style>
