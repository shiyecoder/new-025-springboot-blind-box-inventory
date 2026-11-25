/**
 * 全局时间 / 金额格式化 + 业务字典
 * 全系统统一调用，禁止在模板里手写 slice 或 toLocaleString（需求文档硬性第 9 条）
 */

function pad(n) {
  return n < 10 ? '0' + n : '' + n
}

/**
 * @param {string|number|Date} value 后端统一返回 yyyy-MM-dd HH:mm:ss
 * @param {string} pattern 支持 YYYY MM DD HH mm ss
 */
export function formatTime(value, pattern = 'YYYY-MM-DD HH:mm:ss') {
  if (!value) return '—'
  let d
  if (value instanceof Date) {
    d = value
  } else if (typeof value === 'number') {
    d = new Date(value)
  } else {
    // Safari 不接受 "2026-10-31 09:12:00"
    d = new Date(String(value).replace(/-/g, '/').replace('T', ' ').slice(0, 19))
  }
  if (isNaN(d.getTime())) return String(value)
  return pattern
    .replace('YYYY', d.getFullYear())
    .replace('MM', pad(d.getMonth() + 1))
    .replace('DD', pad(d.getDate()))
    .replace('HH', pad(d.getHours()))
    .replace('mm', pad(d.getMinutes()))
    .replace('ss', pad(d.getSeconds()))
}

export function formatDate(value) {
  return formatTime(value, 'YYYY-MM-DD')
}

export function formatMinute(value) {
  return formatTime(value, 'MM-DD HH:mm')
}

/** 金额：千分位 + 两位小数 */
export function money(value) {
  if (value === null || value === undefined || value === '') return '—'
  const n = Number(value)
  if (isNaN(n)) return String(value)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/** 千分比显示：100.0000 → 100.000‰（保留 3 位，与 decimal(8,4) 精度一致） */
export function permille(value) {
  if (value === null || value === undefined || value === '') return '—'
  const n = Number(value)
  if (isNaN(n)) return String(value)
  return n.toFixed(3) + '‰'
}

/** 百分比显示：用于概率核对页 */
export function percent(value) {
  if (value === null || value === undefined || value === '') return '—'
  const n = Number(value)
  if (isNaN(n)) return String(value)
  return n.toFixed(2) + '%'
}

export const CNY = '¥'

/* ---------------- 字典（与后端 /api/dict 同口径） ---------------- */

export const RARITY = {
  1: { text: '普通', type: 'info', cls: '' },
  2: { text: '稀有', type: 'warning', cls: 'rare' },
  3: { text: '隐藏', type: 'danger', cls: 'legend' }
}

export const SERIES_STATUS = {
  1: { text: '在售', type: 'success' },
  0: { text: '下架', type: 'danger' }
}

export const ORDER_STATUS = {
  0: { text: '待发货', type: 'warning' },
  1: { text: '已发货', type: 'primary' },
  2: { text: '已签收', type: 'success' },
  3: { text: '已取消', type: 'info' }
}

export const EXCHANGE_STATUS = {
  0: { text: '待处理', type: 'warning' },
  1: { text: '已完成', type: 'success' },
  2: { text: '已驳回', type: 'danger' }
}

export const EXCHANGE_TYPE = {
  1: '换积分',
  2: '换指定款'
}

export const ROLE_LABEL = {
  ADMIN: '平台管理员',
  OPERATOR: '运营',
  WAREHOUSE: '仓库',
  PLAYER: '玩家'
}

export function dictText(dict, key) {
  return dict[key] ? dict[key].text : '—'
}

export function dictType(dict, key) {
  return dict[key] ? dict[key].type : 'info'
}

export function rarityClass(rarity) {
  return RARITY[rarity] ? RARITY[rarity].cls : ''
}

/**
 * 库存水位：与后端 WarehouseService 的判定保持一致
 * 0 = 售罄，stock <= safeStock = 告警，其余 = 充足
 */
export function stockLevel(stock, safeStock) {
  if (stock === null || stock === undefined) return { text: '—', type: 'info' }
  if (stock <= 0) return { text: '售罄', type: 'danger' }
  if (stock <= (safeStock || 20)) return { text: '告警', type: 'warning' }
  return { text: '充足', type: 'success' }
}
