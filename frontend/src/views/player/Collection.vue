<template>
  <div class="wrap" style="padding-top: 22px">
    <div class="col-layout">
      <!-- 左：系列进度 -->
      <div class="card" style="margin-top: 0">
        <div class="card-head">
          <h3 class="t13">集卡进度</h3>
          <span class="tiny muted">{{ completedCount }} / {{ list.length }} 已集满</span>
        </div>
        <div class="col-body" v-loading="loading">
          <div
            v-for="c in list"
            :key="c.id"
            class="citem"
            :class="{ on: currentId === c.seriesId }"
            @click="select(c.seriesId)"
          >
            <img class="c-img" :src="c.cover" :alt="c.seriesName" />
            <div style="flex: 1; min-width: 0">
              <div class="between">
                <span class="small" style="font-weight: 600">{{ c.seriesName }}</span>
                <span v-if="c.completed === 1" class="tag legend" style="height: 19px">集满</span>
              </div>
              <div class="tiny mono muted" style="margin-top: 2px">
                {{ c.collectedCount }} / {{ c.totalCount }} 款
              </div>
              <div class="pbar" style="margin-top: 6px; height: 5px">
                <i :style="{ width: pct(c.collectedCount, c.totalCount) + '%' }" />
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && !list.length" description="还没有集卡记录" :image-size="80" />
        </div>
      </div>

      <!-- 右：图鉴 -->
      <div class="card" style="margin-top: 0">
        <div class="card-head tall">
          <div>
            <h3>{{ detail.seriesName || '选择左侧系列' }}</h3>
            <p v-if="detail.seriesId" class="tiny muted" style="margin-top: 4px">
              已集 <b style="color: var(--primary)">{{ detail.collected }}</b> / {{ detail.total }} 款
              <span v-if="detail.completed" style="color: #D63B77; margin-left: 8px">· 该系列已集满</span>
            </p>
          </div>
          <el-button v-if="detail.seriesId" type="primary" plain size="small" @click="goDraw">
            去抽这个系列
          </el-button>
        </div>
        <div class="card-body" v-loading="dLoading">
          <div v-if="detail.figures && detail.figures.length" class="atlas">
            <div
              v-for="f in detail.figures"
              :key="f.id"
              class="acell"
              :class="[rarityClass(f.rarity), { miss: !f.collected }]"
            >
              <img class="a-img" :src="f.image" :alt="f.name" />
              <div class="a-nm">{{ f.collected ? f.name : '未获得' }}</div>
              <span class="tag" :class="rarityClass(f.rarity)" style="height: 19px; font-size: 11px">
                {{ dictText(RARITY, f.rarity) }}
              </span>
            </div>
          </div>
          <el-empty v-else-if="!dLoading" description="点击左侧系列查看图鉴" :image-size="90" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { collectionDetail, playerCollection } from '@/api'
import { RARITY, dictText, rarityClass } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const dLoading = ref(false)
const list = ref([])
const detail = ref({})
const currentId = ref(null)

const completedCount = computed(() => list.value.filter((c) => c.completed === 1).length)

function pct(a, b) {
  if (!b) return 0
  return Math.min(100, Math.round(((a || 0) / b) * 100))
}

async function select(seriesId) {
  currentId.value = seriesId
  dLoading.value = true
  try {
    detail.value = await collectionDetail(seriesId)
  } finally {
    dLoading.value = false
  }
}

function goDraw() {
  router.push(`/player/draw/${detail.value.seriesId}`)
}

onMounted(async () => {
  loading.value = true
  try {
    list.value = await playerCollection()
    if (list.value.length) {
      await select(list.value[0].seriesId)
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.col-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  align-items: start;
}
.col-body {
  padding: 8px 12px;
  max-height: calc(100vh - 210px);
  overflow: auto;
}
.citem {
  display: flex;
  gap: 11px;
  align-items: center;
  padding: 10px;
  border-radius: 12px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: 0.16s;
}
.citem:hover {
  background: #faf8ff;
}
.citem.on {
  background: #f5f1ff;
  border-color: #ddd0ff;
}
.c-img {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f2eefa;
}
.atlas {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 14px;
}
.acell {
  text-align: center;
}
.a-img {
  width: 100%;
  height: 112px;
  border-radius: 12px;
  object-fit: cover;
  display: block;
  background: #f2eefa;
  border: 1px solid var(--line);
}
.acell.rare .a-img {
  border-color: rgba(255, 176, 32, 0.72);
}
.acell.legend .a-img {
  border: 1.5px solid rgba(255, 94, 156, 0.75);
  box-shadow: 0 0 18px rgba(255, 94, 156, 0.18);
}
.acell.miss .a-img {
  /* 未获得只给剪影，不剧透款式长什么样 */
  filter: grayscale(1) brightness(0.32) contrast(1.3);
  opacity: 0.62;
}
.a-nm {
  font-size: 12.5px;
  font-weight: 600;
  margin: 7px 0 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.acell.miss .a-nm {
  color: var(--muted);
  font-weight: 400;
}
</style>
