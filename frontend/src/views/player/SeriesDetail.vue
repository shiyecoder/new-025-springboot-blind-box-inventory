<template>
  <div v-loading="loading">
    <section class="hero slim">
      <div class="row" style="gap: 14px">
        <el-button link style="color: rgba(255, 255, 255, 0.8); padding: 0" @click="router.back()">
          ← 返回大厅
        </el-button>
      </div>
      <div class="dt-head">
        <img v-if="series.cover" class="dt-cover" :src="series.cover" :alt="series.name" />
        <div style="flex: 1; min-width: 0">
          <h1 style="font-size: 26px; line-height: 36px">{{ series.name }}</h1>
          <p style="margin-top: 8px">{{ series.slogan || '概率公开公示，抽得明明白白' }}</p>
          <div class="dt-meta">
            <span>共 <b>{{ series.figureCount || 0 }}</b> 款</span>
            <span>在库 <b>{{ series.totalStock || 0 }}</b> 只</span>
            <span>已抽 <b>{{ series.drawCount || 0 }}</b> 次</span>
            <span>概率合计 <b>{{ permille(series.probabilitySum) }}</b></span>
          </div>
        </div>
        <div class="dt-buy">
          <div class="tiny" style="color: rgba(255, 255, 255, 0.62)">单抽 / 端盒</div>
          <div class="mono" style="font-size: 22px; font-weight: 700; margin-top: 2px">
            ¥{{ money(series.price) }} <span style="opacity: 0.6; font-size: 14px">/</span> ¥{{ money(series.boxPrice) }}
          </div>
          <el-button type="primary" size="large" style="margin-top: 12px; width: 168px" @click="goDraw">
            立即抽盒
          </el-button>
        </div>
      </div>
    </section>

    <div class="wrap lift">
      <div class="card" style="margin-top: 0">
        <div class="card-head tall">
          <div>
            <h3>款式与概率公示</h3>
            <p class="tiny muted" style="margin-top: 4px">
              概率为千分比（‰），同系列合计 1000‰。库存为 0 的款会从随机池剔除，其余款概率按比例归一化。
            </p>
          </div>
          <div class="row">
            <span class="tiny muted">稀有度</span>
            <el-select v-model="rarity" class="mini-select" placeholder="全部" clearable>
              <el-option label="普通" :value="1" />
              <el-option label="稀有" :value="2" />
              <el-option label="隐藏" :value="3" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <div v-if="shown.length" class="figgrid">
            <div
              v-for="f in shown"
              :key="f.id"
              class="figcard"
              :class="[rarityClass(f.rarity), { own: f.collected, out: f.stock <= 0 }]"
            >
              <div class="fig-im-wrap">
                <img class="im" :src="f.image" :alt="f.name" />
                <span v-if="f.collected" class="own-badge">已拥有</span>
                <span v-if="f.stock <= 0" class="out-badge">售罄</span>
              </div>
              <div class="between" style="margin-top: 9px">
                <span class="nm" style="margin: 0">{{ f.name }}</span>
                <span class="tag" :class="rarityClass(f.rarity)">{{ dictText(RARITY, f.rarity) }}</span>
              </div>
              <div class="between" style="margin-top: 8px">
                <span class="tiny mono muted">库存 {{ f.stock }}</span>
                <span class="tiny mono" style="color: var(--primary); font-weight: 600">{{ permille(f.probability) }}</span>
              </div>
              <div class="pbar" style="margin-top: 6px">
                <i :style="{ width: Math.min(100, Number(f.probability) / 2) + '%' }" />
              </div>
            </div>
          </div>
          <el-empty v-else description="没有匹配的款式" :image-size="90" />
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3 class="t13">抽盒规则</h3></div>
        <div class="card-body" style="padding: 8px 18px 16px">
          <div class="rule"><b>1</b><span>单抽按公示概率从「有库存的款」中随机，售罄款不参与随机。</span></div>
          <div class="rule"><b>2</b><span>十连为 10 次独立抽取，可能出现重复款；重复款可提交兑换。</span></div>
          <div class="rule"><b>3</b><span>端盒一次锁定整盒 12 款，保证 12 款不重复，适合想要集齐的玩家。</span></div>
          <div class="rule"><b>4</b><span>每次开盒都会写入记录并保存当时的概率快照，可随时回溯核对。</span></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSeries, getFigures } from '@/api'
import { RARITY, dictText, money, permille, rarityClass } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const series = ref({})
const figures = ref([])
const rarity = ref(null)

const shown = computed(() => {
  const list = figures.value || []
  return rarity.value ? list.filter((f) => f.rarity === rarity.value) : list
})

function goDraw() {
  router.push(`/player/draw/${series.value.id}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const id = route.params.id
    series.value = await getSeries(id)
    figures.value = (series.value.figures && series.value.figures.length)
      ? series.value.figures
      : await getFigures(id)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dt-head {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 16px;
}
.dt-cover {
  width: 132px;
  height: 132px;
  border-radius: 16px;
  object-fit: cover;
  border: 1px solid rgba(255, 255, 255, 0.22);
  flex-shrink: 0;
}
.dt-meta {
  display: flex;
  gap: 26px;
  margin-top: 14px;
  font-size: 12.5px;
  color: rgba(255, 255, 255, 0.66);
}
.dt-meta b {
  color: #fff;
  font-family: 'JetBrains Mono', ui-monospace, Consolas, monospace;
  font-weight: 600;
}
.dt-buy {
  text-align: right;
  flex-shrink: 0;
}
.mini-select {
  width: 116px;
}
.figgrid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 14px;
}
.fig-im-wrap {
  position: relative;
}
.figcard.own .im {
  filter: none;
}
.figcard .im {
  filter: grayscale(0.15);
}
.own-badge,
.out-badge {
  position: absolute;
  top: 7px;
  left: 7px;
  height: 20px;
  padding: 0 7px;
  border-radius: 6px;
  font-size: 11px;
  display: inline-flex;
  align-items: center;
  color: #fff;
  background: rgba(34, 176, 125, 0.92);
}
.out-badge {
  left: auto;
  right: 7px;
  background: rgba(43, 37, 66, 0.72);
}
.rule {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  padding: 8px 0;
  font-size: 13px;
  color: var(--text);
  border-bottom: 1px dashed #f2eefa;
}
.rule:last-child {
  border-bottom: none;
}
.rule b {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 11px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  margin-top: 2px;
}
</style>
