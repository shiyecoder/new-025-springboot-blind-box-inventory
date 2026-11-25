<template>
  <div class="card">
    <div class="card-head">
      <h3>{{ title }}</h3>
      <div class="row">
        <el-select v-model="query.status" class="filter-select" placeholder="全部状态" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已下线" :value="2" />
        </el-select>
        <el-input v-model="query.keyword" class="filter-input" placeholder="搜索标题" clearable />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button type="primary" plain @click="openEdit()">+ 新建{{ mode === 'operator' ? '活动' : '公告' }}</el-button>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column prop="title" label="标题" min-width="240" show-overflow-tooltip />
      <el-table-column label="目标角色" width="120">
        <template #default="{ row }">
          <span class="tag">{{ row.targetRole ? ROLE_LABEL[row.targetRole] || row.targetRole : '全体' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <span class="tag" :class="statusCls(row.publishStatus)">{{ statusText(row.publishStatus) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.publishAt) }}</template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.publishStatus !== 1" link type="primary" @click="changeStatus(row, 1)">发布</el-button>
          <el-button v-else link type="danger" @click="changeStatus(row, 2)">下线</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑' : '新建'" width="560px">
      <el-form :model="form" label-width="86px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="目标角色">
          <el-select v-model="form.targetRole" placeholder="空表示全体" clearable style="width: 220px">
            <el-option v-for="r in roleOptions" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入正文" />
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
import { ElMessage } from 'element-plus'
import { adminNotices, saveNotice, noticeStatus, operatorNotices, operatorSaveNotice, operatorNoticeStatus } from '@/api'
import { formatTime, ROLE_LABEL, dictText } from '@/utils/format'

const props = defineProps({
  mode: { type: String, default: 'admin' },
  title: { type: String, default: '公告管理' }
})

const isOp = props.mode === 'operator'
const listApi = isOp ? operatorNotices : adminNotices
const saveApi = isOp ? operatorSaveNotice : saveNotice
const statusApi = isOp ? operatorNoticeStatus : noticeStatus

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dialog = ref(false)
const form = reactive({ id: null, title: '', content: '', targetRole: '' })
const query = reactive({ status: null, keyword: '', page: 1, size: 10 })

const roleOptions = isOp
  ? [{ value: 'PLAYER', label: '玩家' }]
  : [
      { value: 'PLAYER', label: '玩家' },
      { value: 'OPERATOR', label: '运营' },
      { value: 'WAREHOUSE', label: '仓库' }
    ]

const STATUS = { 0: { text: '草稿', cls: '' }, 1: { text: '已发布', cls: 'ok' }, 2: { text: '已下线', cls: 'danger' } }
const statusText = (v) => dictText(STATUS, v)
const statusCls = (v) => dictText(STATUS, v) && (STATUS[v] ? STATUS[v].cls : '')

async function reload() {
  loading.value = true
  try {
    const data = await listApi(query)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  form.id = row ? row.id : null
  form.title = row ? row.title : ''
  form.content = row ? row.content : ''
  form.targetRole = row ? row.targetRole : isOp ? 'PLAYER' : ''
  dialog.value = true
}

async function save() {
  if (!form.title) {
    ElMessage.warning('请填写标题')
    return
  }
  await saveApi({ ...form })
  ElMessage.success('已保存')
  dialog.value = false
  reload()
}

async function changeStatus(row, status) {
  await statusApi(row.id, status)
  ElMessage.success(status === 1 ? '已发布' : '已下线')
  reload()
}

onMounted(reload)
</script>
