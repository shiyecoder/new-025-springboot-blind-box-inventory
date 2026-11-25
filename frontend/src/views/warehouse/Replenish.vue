<template>
  <div>
    <!-- 汇总卡片 -->
    <div class="grid g4">
      <div class="kpi warn">
        <div class="t">待补款式</div>
        <div class="v">{{ items.length }}<span>款</span></div>
        <div class="ic"><el-icon><Box /></el-icon></div>
      </div>
      <div class="kpi warn">
        <div class="t">总缺口</div>
        <div class="v" style="color: #B77A12">{{ totalGap }}<span>只</span></div>
        <div class="ic"><el-icon><Bottom /></el-icon></div>
      </div>
      <div class="kpi danger">
        <div class="t">已售罄</div>
        <div class="v" style="color: #F0455F">{{ soldOutCount }}<span>款</span></div>
        <div class="ic"><el-icon><CircleClose /></el-icon></div>
      </div>
      <div class="kpi ok">
        <div class="t">涉及系列</div>
        <div class="v">{{ seriesCount }}<span>个</span></div>
        <div class="ic"><el-icon><Files /></el-icon></div>
      </div>
    </div>

    <div class="card">
      <div class="card-head tall">
        <div>
          <h3>补货清单</h3>
          <p class="tiny muted" style="margin-top: 4px">
            按缺口从大到小排列。补货采用「累加」方式，不会覆盖现有库存。
          </p>
        </div>
        <el-button :icon="Refresh" @click="reload">刷新清单</el-button>
      </div>

      <el-table :data="items" v-loading="loading" style="width: 100%">
        <el-table-column label="款式" min-width="240">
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
            <span class="tag" :class="RARITY[row.rarity] ? RARITY[row.rarity].cls : ''">
              <span class="dot" />{{ dictText(RARITY, row.rarity) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="当前库存" width="110" align="right">
          <template #default="{ row }">
            <span class="mono" :style="{ color: row.stock === 0 ? '#F0455F' : '#2B2542' }">{{ row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column label="安全水位" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ row.safeStock }}</span></template>
        </el-table-column>
        <el-table-column label="缺口" width="110" align="right">
          <template #default="{ row }">
            <span class="mono" style="color: #B77A12; font-weight: 600">{{ row.safeStock - row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="row.stock === 0 ? 'danger' : 'warn'">
              <span class="dot" />{{ row.stock === 0 ? '售罄' : '告警' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="建议补货量" width="130" align="right">
          <template #default="{ row }">
            <span class="mono">{{ suggest(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">补货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !items.length" description="所有款式库存均高于安全水位" :image-size="90" />
    </div>

    <el-dialog v-model="dialog" title="补货入库" width="460px">
      <div class="info-row"><span class="k">款式</span><span class="v">{{ current && current.name }}</span></div>
      <div class="info-row"><span class="k">系列</span><span class="v">{{ current && current.seriesName }}</span></div>
      <div class="info-row">
        <span class="k">当前库存</span>
        <span class="v mono">{{ current && current.stock }} / 安全水位 {{ current && current.safeStock }}</span>
      </div>
      <el-form label-width="96px" style="margin-top: 14px">
        <el-form-item label="补货数量">
          <el-input-number v-model="form.quantity" :min="1" :max="9999" :step="10" style="width: 180px" />
        </el-form-item>
        <el-form-item label="补后库存">
          <span class="mono" style="font-weight: 600">{{ (current ? current.stock : 0) + form.quantity }}</span>
          <span class="tiny muted" style="margin-left: 10px">累加到现有库存</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">确认入库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Box, Bottom, CircleClose, Files, Refresh } from '@element-plus/icons-vue'
import { replenishList, replenishStock } from '@/api'
import { RARITY, dictText } from '@/utils/format'

const loading = ref(false)
const items = ref([])
const dialog = ref(false)
const current = ref(null)
const form = reactive({ quantity: 50 })

const totalGap = computed(() => items.value.reduce((s, f) => s + Math.max(0, f.safeStock - f.stock), 0))
const soldOutCount = computed(() => items.value.filter((f) => f.stock <= 0).length)
const seriesCount = computed(() => new Set(items.value.map((f) => f.seriesId)).size)

/** 建议补到安全水位的 1.5 倍，取整到 10 的倍数 */
function suggest(row) {
  const target = Math.ceil((row.safeStock * 1.5 - row.stock) / 10) * 10
  return Math.max(10, target)
}

async function reload() {
  loading.value = true
  try {
    items.value = await replenishList()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  current.value = row
  form.quantity = suggest(row)
  dialog.value = true
}

async function submit() {
  await replenishStock(current.value.id, form.quantity)
  ElMessage.success(`已入库 ${form.quantity} 只`)
  dialog.value = false
  reload()
}

onMounted(reload)
</script>
