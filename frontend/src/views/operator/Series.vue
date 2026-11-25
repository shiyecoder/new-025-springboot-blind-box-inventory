<template>
  <div class="card">
    <div class="card-head">
      <h3>盲盒系列</h3>
      <div class="row">
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索系列名" clearable />
        <el-select v-model="query.status" class="filter-select" placeholder="全部状态" clearable>
          <el-option label="在售" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button type="primary" plain @click="openEdit()">+ 新建系列</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="系列" min-width="210">
        <template #default="{ row }">
          <div class="row">
            <img class="tb-img" :src="row.cover" :alt="row.name" />
            <div>
              <div>{{ row.name }}</div>
              <div class="tiny muted">{{ row.figureCount }} 款 · {{ row.slogan || '—' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="价格（单抽 / 端盒）" width="160" align="right">
        <template #default="{ row }">
          <div class="mono">¥{{ money(row.price) }}</div>
          <div class="mono tiny muted">¥{{ money(row.boxPrice) }}</div>
        </template>
      </el-table-column>
      <el-table-column label="概率合计" width="110" align="right">
        <template #default="{ row }">
          <span class="tag" :class="Number(row.probabilitySum) === 1000 ? 'ok' : 'danger'">
            {{ Number(row.probabilitySum) }}‰
          </span>
        </template>
      </el-table-column>
      <el-table-column label="总库存" width="90" align="right">
        <template #default="{ row }"><span class="mono">{{ row.totalStock }}</span></template>
      </el-table-column>
      <el-table-column label="已抽" width="80" align="right">
        <template #default="{ row }"><span class="mono">{{ row.drawCount }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <span class="tag" :class="row.status === 1 ? 'ok' : 'danger'">
            <span class="dot" />{{ row.status === 1 ? '在售' : '下架' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="172" align="right" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="goFigures(row)">款式</el-button>
          <el-button link :type="row.status === 1 ? 'danger' : 'primary'" @click="toggle(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑系列' : '新建系列'" width="620px">
      <el-form :model="form" label-width="94px">
        <el-form-item label="系列名">
          <el-input v-model="form.name" placeholder="如：星球漫游者" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.slogan" placeholder="如：STAR WANDERER · 第 4 弹" />
        </el-form-item>
        <el-form-item label="封面">
          <ImgUploader v-model="form.cover" biz-type="series" tip="系列封面" />
        </el-form-item>
        <el-form-item label="单抽价">
          <el-input-number v-model="form.price" :min="1" :precision="2" :step="1" style="width: 200px" />
          <span class="tiny muted" style="margin-left: 10px">元 / 抽</span>
        </el-form-item>
        <el-form-item label="端盒价">
          <el-input-number v-model="form.boxPrice" :min="0" :precision="2" :step="10" style="width: 200px" />
          <span class="tiny muted" style="margin-left: 10px">端盒固定 12 款不重复</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">在售</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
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
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImgUploader from '@/components/ImgUploader.vue'
import { operatorSeries, saveSeries, toggleSeries } from '@/api'
import { money } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dialog = ref(false)
const query = reactive({ keyword: '', status: null, page: 1, size: 10 })
const form = reactive({ id: null, name: '', slogan: '', cover: '', price: 59, boxPrice: 672, status: 1 })

async function reload() {
  loading.value = true
  try {
    const data = await operatorSeries(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  form.id = row ? row.id : null
  form.name = row ? row.name : ''
  form.slogan = row ? row.slogan : ''
  form.cover = row ? row.cover : ''
  form.price = row ? Number(row.price) : 59
  form.boxPrice = row ? Number(row.boxPrice) : 672
  form.status = row ? row.status : 1
  dialog.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写系列名')
    return
  }
  await saveSeries({ ...form })
  ElMessage.success('已保存')
  dialog.value = false
  reload()
}

async function toggle(row) {
  const word = row.status === 1 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确认${word}「${row.name}」？下架后玩家端不可见。`, '提示', { type: 'warning' })
    await toggleSeries(row.id)
    ElMessage.success(`已${word}`)
    reload()
  } catch (e) {
    /* 取消 */
  }
}

function goFigures(row) {
  router.push({ path: '/operator/figures', query: { seriesId: row.id } })
}

onMounted(reload)
</script>
