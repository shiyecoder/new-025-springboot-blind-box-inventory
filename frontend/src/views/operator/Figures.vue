<template>
  <div>
    <div v-if="currentSeries" class="card" style="margin: 0 0 16px">
      <div class="card-body between">
        <div class="row" style="gap: 14px">
          <div>
            <div class="small muted">当前系列</div>
            <div style="font-size: 16px; font-weight: 600">{{ currentSeries.name }}</div>
          </div>
          <div style="height: 34px; width: 1px; background: var(--line)" />
          <div>
            <div class="small muted">概率合计</div>
            <span class="tag" :class="probOk ? 'ok' : 'danger'" style="margin-top: 2px">
              <span class="dot" />{{ probSum }}‰ / 1000‰
            </span>
          </div>
          <div>
            <div class="small muted">款式数</div>
            <div class="mono">{{ figures.length }}</div>
          </div>
          <div>
            <div class="small muted">在库款数</div>
            <div class="mono">{{ inStock }}</div>
          </div>
        </div>
        <div class="row">
          <el-button @click="$router.push('/operator/probability?seriesId=' + query.seriesId)">概率核对</el-button>
          <el-button type="primary" @click="openEdit()">+ 新增款式</el-button>
        </div>
      </div>
    </div>

    <div class="card" style="margin: 0">
      <div class="card-head">
        <h3>款式与概率</h3>
        <div class="row">
          <el-select v-model="query.seriesId" class="filter-select" placeholder="全部系列" clearable @change="onSeriesChange">
            <el-option v-for="s in seriesOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-select v-model="query.rarity" class="filter-select" placeholder="全部稀有度" clearable>
            <el-option label="普通" :value="1" />
            <el-option label="稀有" :value="2" />
            <el-option label="隐藏" :value="3" />
          </el-select>
          <el-input v-model="query.keyword" class="filter-input" placeholder="搜索款式名" clearable />
          <el-button type="primary" @click="reload">查询</el-button>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="款式" min-width="220">
          <template #default="{ row }">
            <div class="row">
              <img class="tb-img" :src="row.image" :alt="row.name" />
              <div>
                <div>{{ row.name }}</div>
                <div class="tiny muted">{{ row.seriesName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="稀有度" width="100">
          <template #default="{ row }">
            <span class="tag" :class="RARITY[row.rarity].cls">
              <span class="dot" />{{ RARITY[row.rarity].text }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="配置概率" width="120" align="right">
          <template #default="{ row }">
            <span class="mono" :style="{ color: row.rarity === 3 ? '#D63B77' : row.rarity === 2 ? '#B77A12' : '#2B2542' }">
              {{ permille(row.probability) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100" align="right">
          <template #default="{ row }"><span class="mono">{{ row.stock }}</span></template>
        </el-table-column>
        <el-table-column label="安全水位" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ row.safeStock }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="tag" :class="row.stock > 0 ? 'ok' : 'danger'">
              {{ row.stock > 0 ? '进入随机池' : '售罄已剔除' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑款式' : '新增款式'" width="620px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="所属系列">
          <el-select v-model="form.seriesId" style="width: 240px">
            <el-option v-for="s in seriesOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="款式名">
          <el-input v-model="form.name" placeholder="如：星轨领航员" />
        </el-form-item>
        <el-form-item label="图片">
          <ImgUploader v-model="form.image" biz-type="figure" tip="款式图" />
        </el-form-item>
        <el-form-item label="稀有度">
          <el-radio-group v-model="form.rarity">
            <el-radio :value="1">普通</el-radio>
            <el-radio :value="2">稀有</el-radio>
            <el-radio :value="3">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="概率（‰）">
          <el-input-number v-model="form.probability" :min="0.0001" :max="1000" :precision="4" :step="5" style="width: 180px" />
          <span class="tiny muted" style="margin-left: 10px">
            保存后该系列合计必须等于 1000‰，否则拒绝
          </span>
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" :step="10" style="width: 180px" />
        </el-form-item>
        <el-form-item label="安全水位">
          <el-input-number v-model="form.safeStock" :min="0" :step="5" style="width: 180px" />
          <span class="tiny muted" style="margin-left: 10px">低于该值进入仓库补货清单</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImgUploader from '@/components/ImgUploader.vue'
import { operatorSeries, operatorFigures, figuresOfSeries, saveFigure, deleteFigure } from '@/api'
import { permille, RARITY } from '@/utils/format'

const route = useRoute()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const seriesOptions = ref([])
const figures = ref([])
const dialog = ref(false)

const query = reactive({ seriesId: null, rarity: null, keyword: '', page: 1, size: 10 })
const form = reactive({
  id: null, seriesId: null, name: '', image: '', rarity: 1, probability: 100, stock: 100, safeStock: 20
})

const currentSeries = computed(() => seriesOptions.value.find((s) => s.id === query.seriesId) || null)
const probSum = computed(() => figures.value.reduce((s, f) => s + Number(f.probability), 0))
const probOk = computed(() => Number(probSum.value) === 1000)
const inStock = computed(() => figures.value.filter((f) => f.stock > 0).length)

async function loadSeries() {
  const data = await operatorSeries({ page: 1, size: 100 })
  seriesOptions.value = data.records || []
  if (!query.seriesId && seriesOptions.value.length) {
    query.seriesId = Number(route.query.seriesId) || seriesOptions.value[0].id
  }
  await loadFiguresOfSeries()
}

async function loadFiguresOfSeries() {
  if (!query.seriesId) {
    figures.value = []
    return
  }
  figures.value = await figuresOfSeries(query.seriesId)
}

async function reload() {
  loading.value = true
  try {
    const data = await operatorFigures(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function onSeriesChange() {
  await loadFiguresOfSeries()
  query.page = 1
  reload()
}

function openEdit(row) {
  form.id = row ? row.id : null
  form.seriesId = row ? row.seriesId : query.seriesId
  form.name = row ? row.name : ''
  form.image = row ? row.image : ''
  form.rarity = row ? row.rarity : 1
  form.probability = row ? Number(row.probability) : 100
  form.stock = row ? row.stock : 100
  form.safeStock = row ? row.safeStock : 20
  dialog.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写款式名')
    return
  }
  try {
    await saveFigure({ ...form })
    ElMessage.success('已保存')
    dialog.value = false
    await loadFiguresOfSeries()
    reload()
  } catch (e) {
    /* 概率校验失败时后端会返回明确原因，request.js 已提示 */
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除款式「${row.name}」？`, '提示', { type: 'warning' })
    await deleteFigure(row.id)
    ElMessage.success('已删除')
    await loadFiguresOfSeries()
    reload()
  } catch (e) {
    /* 取消 */
  }
}

onMounted(async () => {
  await loadSeries()
  reload()
})
</script>
