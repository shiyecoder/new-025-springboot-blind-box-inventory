<template>
  <div>
    <section class="hero slim">
      <div class="between">
        <div>
          <el-button link style="color: rgba(255, 255, 255, 0.8); padding: 0" @click="back">
            ← {{ series.name || '抽盒' }}
          </el-button>
          <h1 style="font-size: 26px; line-height: 36px; margin-top: 8px">开盒台</h1>
          <p style="margin-top: 6px">
            概率实时公示，每次开盒都会写入记录与概率快照。当前随机池
            <b style="color: #fff">{{ poolCount }}</b> 款，
            其中隐藏款 <b style="color: #FF9EC0">{{ legendLeft }}</b> 只。
          </p>
        </div>
        <div class="pool-box">
          <div class="tiny" style="color: rgba(255, 255, 255, 0.6)">我的可用积分</div>
          <div class="mono" style="font-size: 26px; font-weight: 700">{{ points }}</div>
        </div>
      </div>
    </section>

    <div class="wrap lift">
      <div class="grid g2" style="align-items: start">
        <!-- 左：开盒操作 -->
        <div class="card" style="margin-top: 0">
          <div class="card-head"><h3>选择开盒方式</h3></div>
          <div class="card-body">
            <div class="way" :class="{ on: count === 1 }" @click="count = 1">
              <div>
                <div class="way-t">单抽</div>
                <div class="tiny muted">从随机池按概率抽 1 款</div>
              </div>
              <div class="price">¥{{ money(series.price) }}</div>
            </div>
            <div class="way" :class="{ on: count === 10 }" @click="count = 10">
              <div>
                <div class="way-t">十连抽</div>
                <div class="tiny muted">连抽 10 次，可能有重复款</div>
              </div>
              <div class="price">¥{{ money(tenPrice) }}</div>
            </div>
            <div class="way" :class="{ on: boxMode }" @click="openBox">
              <div>
                <div class="way-t">端盒 · 12 款不重复</div>
                <div class="tiny muted">一次锁定整盒，保证款式不重复</div>
              </div>
              <div class="price">¥{{ money(series.boxPrice) }}</div>
            </div>

            <el-button
              type="primary"
              size="large"
              style="width: 100%; height: 46px; margin-top: 18px; letter-spacing: 0.1em"
              :loading="drawing"
              @click="open"
            >
              {{ boxMode ? '购买端盒' : count === 10 ? '十连开盒' : '开启一个盲盒' }}
            </el-button>
            <p class="tiny muted" style="margin-top: 10px; text-align: center">
              开盒即视为同意《抽盒规则》，结果由服务端按概率生成，不可撤销
            </p>
          </div>
        </div>

        <!-- 右：随机池概览 -->
        <div class="card" style="margin-top: 0">
          <div class="card-head">
            <h3 class="t13">随机池概览</h3>
            <span class="tiny muted">概率已归一化</span>
          </div>
          <div class="card-body pool-grid">
            <div v-for="f in pool" :key="f.id" class="pool-row">
              <img class="p-img" :src="f.image" :alt="f.name" />
              <div style="flex: 1; min-width: 0">
                <div class="between">
                  <span class="small" style="font-weight: 600">{{ f.name }}</span>
                  <span class="tiny mono" style="color: var(--primary); font-weight: 600">
                    {{ permille(f.probability) }}
                  </span>
                </div>
                <div class="pbar" style="margin-top: 6px">
                  <i :style="{ width: Math.min(100, Number(f.probability) / 2) + '%',
                               background: f.rarity === 3 ? 'linear-gradient(90deg,#FF5E9C,#FF9EC0)'
                                 : f.rarity === 2 ? 'linear-gradient(90deg,#FFB020,#FFD37A)' : '' }" />
                </div>
              </div>
              <span class="tag" :class="rarityClass(f.rarity)">{{ dictText(RARITY, f.rarity) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 开盒结果 -->
      <div v-if="results.length" class="card">
        <div class="card-head">
          <h3 class="t13">
            开盒结果
            <span class="tiny muted" style="margin-left: 8px">共 {{ results.length }} 款</span>
          </h3>
          <div class="row">
            <span v-if="legendHit" class="tag legend"><span class="dot" />抽中隐藏款！</span>
            <el-button link type="primary" @click="results = []">收起</el-button>
          </div>
        </div>
        <div class="card-body">
          <div class="res-grid">
            <div
              v-for="(r, i) in results"
              :key="i"
              class="pull-card"
              :class="r.rarity === 3 ? 'legend' : r.rarity === 2 ? 'rare' : ''"
              :style="{ animationDelay: i * 40 + 'ms' }"
            >
              <img class="res-img" :src="r.image" :alt="r.figureName" />
              <div class="res-t">{{ r.figureName }}</div>
              <div class="between" style="margin-top: 6px">
                <span class="tag" :class="rarityClass(r.rarity)">{{ dictText(RARITY, r.rarity) }}</span>
                <span class="tiny mono muted">{{ permille(r.probabilitySnapshot) }}</span>
              </div>
            </div>
          </div>
          <div class="between" style="margin-top: 14px">
            <span class="tiny muted">重复款可在「重复款兑换」中提交换积分或换指定款</span>
            <div class="row">
              <el-button :loading="posterLoading" @click="savePoster">保存开盒海报</el-button>
              <el-button @click="goExchange">去兑换</el-button>
              <el-button type="primary" @click="open">再抽一次</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 端盒收货信息 -->
    <el-dialog v-model="boxDialog" title="填写收货信息" width="520px">
      <div class="tiny muted" style="margin-bottom: 12px">
        端盒为实物发货，仓库登记快递单号后可在「我的端盒」查看物流状态。
      </div>
      <el-form label-width="86px">
        <el-form-item label="收货人">
          <el-input v-model="form.receiver" placeholder="请输入收货人姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="form.address" type="textarea" :rows="2" placeholder="省 / 市 / 区 + 详细地址" maxlength="80" />
        </el-form-item>
        <el-form-item label="端盒金额">
          <span class="mono" style="font-weight: 600; color: #D6336C">¥{{ money(series.boxPrice) }}</span>
          <span class="tiny muted" style="margin-left: 10px">12 款不重复</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="boxDialog = false">取消</el-button>
        <el-button type="primary" :loading="drawing" @click="confirmBox">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { buyBox, doDraw, getFigures, getSeries, playerHome } from '@/api'
import { drawPullPoster, downloadDataUrl } from '@/utils/poster'
import { RARITY, dictText, money, permille, rarityClass } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const series = ref({})
const figures = ref([])
const points = ref(0)
const count = ref(1)
const boxMode = ref(false)
const drawing = ref(false)
const results = ref([])
const boxDialog = ref(false)
const form = reactive({ receiver: '', phone: '', address: '' })
const posterLoading = ref(false)

const pool = computed(() => (figures.value || []).filter((f) => f.stock > 0))
const poolCount = computed(() => pool.value.length)
const legendLeft = computed(() =>
  pool.value.filter((f) => f.rarity === 3).reduce((s, f) => s + f.stock, 0)
)
const tenPrice = computed(() => Number(series.value.price || 0) * 10)
const legendHit = computed(() => results.value.some((r) => r.rarity === 3))

function back() {
  router.push(`/player/series/${series.value.id}`)
}

/** 需求文档 3.2：结果分享 —— 把本次结果画成海报保存到本地 */
async function savePoster() {
  if (!results.value.length) return
  posterLoading.value = true
  try {
    const url = await drawPullPoster({
      seriesName: series.value.name,
      items: results.value.map((r) => ({
        figureName: r.figureName,
        image: r.image,
        rarity: r.rarity
      }))
    })
    downloadDataUrl(url, `${series.value.name || '开盒结果'}-开盒结果.png`)
    ElMessage.success('海报已保存到本地')
  } catch (e) {
    ElMessage.error('海报生成失败，请重试')
  } finally {
    posterLoading.value = false
  }
}

function goExchange() {
  router.push('/player/exchange')
}

function openBox() {
  boxMode.value = true
  boxDialog.value = true
}

async function open() {
  if (boxMode.value) {
    boxDialog.value = true
    return
  }
  drawing.value = true
  try {
    results.value = await doDraw({ seriesId: series.value.id, count: count.value })
    const legend = results.value.filter((r) => r.rarity === 3).length
    ElMessage.success(legend ? `开盒完成，抽中 ${legend} 个隐藏款！` : '开盒完成')
    const home = await playerHome()
    points.value = (home.kpi && home.kpi.points) || 0
    figures.value = await getFigures(series.value.id)
  } finally {
    drawing.value = false
  }
}

async function confirmBox() {
  if (!form.receiver.trim() || !form.phone.trim() || !form.address.trim()) {
    ElMessage.warning('请填写完整的收货人、电话与地址')
    return
  }
  drawing.value = true
  try {
    const data = await buyBox({ seriesId: series.value.id, ...form })
    results.value = (data.items || []).map((it) => ({
      figureName: it.figureName,
      image: it.image,
      rarity: it.rarity,
      probabilitySnapshot: null
    }))
    boxDialog.value = false
    boxMode.value = false
    ElMessage.success(`端盒下单成功，订单号 ${data.orderNo}`)
    figures.value = await getFigures(series.value.id)
  } finally {
    drawing.value = false
  }
}

onMounted(async () => {
  const id = route.params.id
  series.value = await getSeries(id)
  figures.value = (series.value.figures && series.value.figures.length)
    ? series.value.figures
    : await getFigures(id)
  const home = await playerHome()
  points.value = (home.kpi && home.kpi.points) || 0
})
</script>

<style scoped>
.pool-box {
  text-align: right;
  flex-shrink: 0;
}
.way {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1.5px solid var(--line);
  border-radius: 12px;
  padding: 13px 16px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: 0.18s;
}
.way:hover {
  border-color: #cbb9ff;
}
.way.on {
  border-color: var(--primary);
  background: #faf8ff;
  box-shadow: 0 0 0 3px rgba(122, 77, 255, 0.08);
}
.way-t {
  font-size: 14px;
  font-weight: 600;
}
.way .price {
  font-size: 18px;
}
.pool-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 20px;
  padding: 8px 18px 14px;
  align-content: start;
}
.pool-row {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 8px 0;
  border-bottom: 1px dashed #f2eefa;
}
.pool-row:last-child {
  border-bottom: none;
}
.p-img {
  width: 40px;
  height: 40px;
  border-radius: 9px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f2eefa;
}
.res-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(148px, 1fr));
  gap: 12px;
}
.res-img {
  width: 100%;
  height: 118px;
  border-radius: 10px;
  object-fit: cover;
  display: block;
  background: #f2eefa;
}
.res-t {
  font-size: 13px;
  font-weight: 600;
  margin-top: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
