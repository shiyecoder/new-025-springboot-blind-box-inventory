<template>
  <div>
    <section class="hero">
      <h1>今天，也是拆盒的一天</h1>
      <p>
        盲盒星球收录了 {{ seriesTotal }} 个潮玩系列，每个系列的概率全部公开公示。
        开盒结果看得见、重复款换得掉、整盒抽不重复 —— 抽得开心，也抽得明白。
      </p>
      <div class="hero-kpis">
        <div class="hk">
          <b>{{ kpi.drawTotal || 0 }}</b>
          <span>累计开盒</span>
        </div>
        <div class="hk">
          <b>{{ kpi.collectedSeries || 0 }}</b>
          <span>集满系列</span>
        </div>
        <div class="hk">
          <b>{{ kpi.duplicateCount || 0 }}</b>
          <span>可兑换重复款</span>
        </div>
        <div class="hk">
          <b>{{ kpi.points || 0 }}</b>
          <span>可用积分</span>
        </div>
      </div>
    </section>

    <div class="wrap lift">
      <div class="card">
        <div class="card-head tall">
          <div>
            <h3>在售系列</h3>
            <p class="tiny muted" style="margin-top: 4px">点击卡片查看款式与概率公示，再决定抽哪一盒</p>
          </div>
          <el-input
            v-model="keyword"
            class="filter-input"
            placeholder="搜索系列名"
            clearable
            @keyup.enter="loadSeries"
            @clear="loadSeries"
          />
        </div>

        <div v-loading="loading" class="card-body">
          <div v-if="series.length" class="bgrid">
            <router-link
              v-for="s in series"
              :key="s.id"
              class="bcard"
              :to="`/player/series/${s.id}`"
            >
              <img class="ph" :src="s.cover" :alt="s.name" />
              <div class="bd">
                <div class="nm">{{ s.name }}</div>
                <div class="tiny muted" style="margin-top: 4px; min-height: 18px">{{ s.slogan }}</div>
                <div class="meta">
                  <span class="price">¥{{ money(s.price) }}</span>
                  <span class="tiny muted">{{ s.figureCount }} 款 · 已抽 {{ s.drawCount }}</span>
                </div>
              </div>
            </router-link>
          </div>
          <el-empty v-else-if="!loading" description="没有匹配的系列" :image-size="90" />
        </div>
      </div>

      <div class="grid g2" style="margin-top: 16px; align-items: start">
        <div class="card" style="margin-top: 0">
          <div class="card-head">
            <h3 class="t13">最近开盒</h3>
            <router-link to="/player/records" class="tiny" style="color: var(--primary)">全部记录 →</router-link>
          </div>
          <div class="card-body" style="padding: 6px 18px">
            <div v-for="r in recent" :key="r.id" class="recent-row">
              <img class="r-img" :src="r.figureImage" :alt="r.figureName" />
              <div style="flex: 1; min-width: 0">
                <div class="small" style="font-weight: 600">{{ r.figureName }}</div>
                <div class="tiny muted">{{ r.seriesName }} · {{ formatMinute(r.drawTime) }}</div>
              </div>
              <span class="tag" :class="rarityClass(r.rarity)">{{ dictText(RARITY, r.rarity) }}</span>
            </div>
            <el-empty v-if="!recent.length" description="还没有开盒记录，去抽一盒试试" :image-size="72" />
          </div>
        </div>

        <div class="card" style="margin-top: 0">
          <div class="card-head">
            <h3 class="t13">集卡进度</h3>
            <router-link to="/player/collection" class="tiny" style="color: var(--primary)">查看图鉴 →</router-link>
          </div>
          <div class="card-body" style="padding: 12px 18px">
            <div v-for="c in collections.slice(0, 5)" :key="c.id" class="col-row">
              <img class="r-img" :src="c.cover" :alt="c.seriesName" />
              <div style="flex: 1; min-width: 0">
                <div class="between">
                  <span class="small" style="font-weight: 600">{{ c.seriesName }}</span>
                  <span class="tiny mono muted">{{ c.collectedCount }} / {{ c.totalCount }}</span>
                </div>
                <div class="pbar" style="margin-top: 7px">
                  <i :style="{ width: pct(c.collectedCount, c.totalCount) + '%' }" />
                </div>
              </div>
              <span v-if="c.completed === 1" class="tag legend"><span class="dot" />已集满</span>
            </div>
            <el-empty v-if="!collections.length" description="还没有集卡，抽盒后自动记录" :image-size="72" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getSeriesList, playerHome } from '@/api'
import { RARITY, dictText, formatMinute, money, rarityClass } from '@/utils/format'

const loading = ref(false)
const series = ref([])
const seriesTotal = ref(0)
const keyword = ref('')
const kpi = ref({})
const recent = ref([])
const collections = ref([])

function pct(a, b) {
  if (!b) return 0
  return Math.min(100, Math.round(((a || 0) / b) * 100))
}

async function loadSeries() {
  loading.value = true
  try {
    const data = await getSeriesList({ keyword: keyword.value, page: 1, size: 12 })
    series.value = data.records || []
    seriesTotal.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const home = await playerHome()
  kpi.value = home.kpi || {}
  recent.value = home.recentDraws || []
  collections.value = (home.collections || []).sort((a, b) => a.collectedCount - b.collectedCount)
  await loadSeries()
})
</script>

<style scoped>
.hero-kpis {
  display: flex;
  gap: 42px;
  margin-top: 26px;
}
.hero-kpis .hk b {
  display: block;
  font-size: 26px;
  line-height: 34px;
  font-family: 'JetBrains Mono', ui-monospace, Consolas, monospace;
}
.hero-kpis .hk span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.62);
  letter-spacing: 0.04em;
}
.recent-row,
.col-row {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 9px 0;
  border-bottom: 1px dashed #f2eefa;
}
.recent-row:last-child,
.col-row:last-child {
  border-bottom: none;
}
.r-img {
  width: 42px;
  height: 42px;
  border-radius: 9px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f2eefa;
}
</style>
