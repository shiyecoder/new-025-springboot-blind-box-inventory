/**
 * 开盒结果分享图（Canvas 纯手绘，不引第三方库）
 * 需求文档 3.2「结果分享：生成分享图」——玩家把本次开盒结果导成一张海报保存到本地。
 *
 * 用法：
 *   const url = await drawPullPoster({ seriesName, items })
 *   downloadDataUrl(url, '开盒结果.png')
 *
 * items 元素：{ figureName, image, rarity }，图片为同源相对路径（/uploads/...）
 */

const W = 1080
const H = 1440
const PAD = 72

const COLORS = {
  bg1: '#1B1036',
  bg2: '#3B1D6B',
  bg3: '#5B2AA0',
  accent: '#FFB020',
  legend: '#FF5E9C',
  ink: '#1E1B30',
  muted: '#7B7594',
  line: '#EAE6F5'
}

const RARITY_TEXT = { 1: '普通', 2: '稀有', 3: '隐藏' }
const RARITY_COLOR = { 1: '#7A4DFF', 2: '#B77A12', 3: '#D63B77' }
const RARITY_BG = { 1: 'rgba(122,77,255,0.12)', 2: 'rgba(255,176,32,0.2)', 3: 'rgba(255,94,156,0.18)' }

function roundRect(ctx, x, y, w, h, r) {
  const rr = Math.min(r, w / 2, h / 2)
  ctx.beginPath()
  ctx.moveTo(x + rr, y)
  ctx.arcTo(x + w, y, x + w, y + h, rr)
  ctx.arcTo(x + w, y + h, x, y + h, rr)
  ctx.arcTo(x, y + h, x, y, rr)
  ctx.arcTo(x, y, x + w, y, rr)
  ctx.closePath()
}

function loadImage(src) {
  return new Promise((resolve) => {
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = () => resolve(null)
    img.src = src
  })
}

function coverDraw(ctx, img, x, y, w, h, r) {
  // 等比裁切填充（object-fit: cover 等价实现）
  const scale = Math.max(w / img.width, h / img.height)
  const dw = img.width * scale
  const dh = img.height * scale
  ctx.save()
  roundRect(ctx, x, y, w, h, r)
  ctx.clip()
  ctx.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh)
  ctx.restore()
}

export async function drawPullPoster({ seriesName = '盲盒星球', items = [], time = new Date() } = {}) {
  const canvas = document.createElement('canvas')
  canvas.width = W
  canvas.height = H
  const ctx = canvas.getContext('2d')

  // 背景
  const bg = ctx.createLinearGradient(0, 0, W, H)
  bg.addColorStop(0, COLORS.bg1)
  bg.addColorStop(0.55, COLORS.bg2)
  bg.addColorStop(1, COLORS.bg3)
  ctx.fillStyle = bg
  ctx.fillRect(0, 0, W, H)

  const glow = ctx.createRadialGradient(W * 0.82, 120, 20, W * 0.82, 120, 620)
  glow.addColorStop(0, 'rgba(255,94,156,0.42)')
  glow.addColorStop(1, 'rgba(255,94,156,0)')
  ctx.fillStyle = glow
  ctx.fillRect(0, 0, W, H)

  const glow2 = ctx.createRadialGradient(W * 0.1, H * 0.95, 20, W * 0.1, H * 0.95, 520)
  glow2.addColorStop(0, 'rgba(255,176,32,0.3)')
  glow2.addColorStop(1, 'rgba(255,176,32,0)')
  ctx.fillStyle = glow2
  ctx.fillRect(0, 0, W, H)

  // 顶部品牌
  ctx.fillStyle = 'rgba(255,255,255,0.72)'
  ctx.font = '600 26px "PingFang SC","Microsoft YaHei",sans-serif'
  ctx.fillText('盲盒星球 · BLINDBOX', PAD, 118)

  ctx.fillStyle = '#FFFFFF'
  ctx.font = '700 60px "PingFang SC","Microsoft YaHei",sans-serif'
  const title = items.length > 1 ? `这一盒，开了 ${items.length} 款` : '这一刻，开出心跳'
  ctx.fillText(title, PAD, 200)

  ctx.fillStyle = 'rgba(255,255,255,0.7)'
  ctx.font = '400 28px "PingFang SC","Microsoft YaHei",sans-serif'
  ctx.fillText(seriesName, PAD, 250)

  // 款式网格
  const cols = items.length <= 4 ? 2 : 3
  const rows = Math.max(1, Math.ceil(items.length / cols))
  const gridTop = 310
  const gap = 22
  const cellW = (W - PAD * 2 - gap * (cols - 1)) / cols
  const cellH = Math.min(320, (H - gridTop - 200 - gap * (rows - 1)) / rows)
  const imgH = cellH - 96

  const images = await Promise.all(items.map((it) => (it.image ? loadImage(it.image) : Promise.resolve(null))))

  items.forEach((it, i) => {
    const cx = PAD + (i % cols) * (cellW + gap)
    const cy = gridTop + Math.floor(i / cols) * (cellH + gap)

    ctx.save()
    ctx.shadowColor = 'rgba(0,0,0,0.28)'
    ctx.shadowBlur = 18
    ctx.shadowOffsetY = 8
    ctx.fillStyle = '#FFFFFF'
    roundRect(ctx, cx, cy, cellW, cellH, 20)
    ctx.fill()
    ctx.restore()

    const img = images[i]
    if (img) {
      coverDraw(ctx, img, cx + 10, cy + 10, cellW - 20, imgH, 14)
    } else {
      ctx.fillStyle = '#F2EEFA'
      roundRect(ctx, cx + 10, cy + 10, cellW - 20, imgH, 14)
      ctx.fill()
    }

    // 稀有款描边
    if (it.rarity >= 2) {
      ctx.strokeStyle = it.rarity === 3 ? 'rgba(255,94,156,0.9)' : 'rgba(255,176,32,0.9)'
      ctx.lineWidth = 3
      roundRect(ctx, cx + 10, cy + 10, cellW - 20, imgH, 14)
      ctx.stroke()
    }

    // 名称
    ctx.fillStyle = COLORS.ink
    ctx.font = '600 24px "PingFang SC","Microsoft YaHei",sans-serif'
    const name = it.figureName || '未知款式'
    let text = name
    while (ctx.measureText(text).width > cellW - 28 && text.length > 1) {
      text = text.slice(0, -1)
    }
    ctx.fillText(text === name ? name : text + '…', cx + 14, cy + imgH + 40)

    // 稀有度小标签
    const label = RARITY_TEXT[it.rarity] || '普通'
    ctx.font = '500 20px "PingFang SC","Microsoft YaHei",sans-serif'
    const tw = ctx.measureText(label).width
    ctx.fillStyle = RARITY_BG[it.rarity] || RARITY_BG[1]
    roundRect(ctx, cx + 14, cy + imgH + 50, tw + 24, 28, 14)
    ctx.fill()
    ctx.fillStyle = RARITY_COLOR[it.rarity] || RARITY_COLOR[1]
    ctx.fillText(label, cx + 26, cy + imgH + 70)
  })

  // 底部说明
  const footY = H - 120
  ctx.strokeStyle = 'rgba(255,255,255,0.18)'
  ctx.lineWidth = 1
  ctx.beginPath()
  ctx.moveTo(PAD, footY - 34)
  ctx.lineTo(W - PAD, footY - 34)
  ctx.stroke()

  ctx.fillStyle = 'rgba(255,255,255,0.82)'
  ctx.font = '400 26px "PingFang SC","Microsoft YaHei",sans-serif'
  ctx.fillText('概率公开公示 · 每次开盒都保存概率快照，可回溯核对', PAD, footY)

  const d = time instanceof Date ? time : new Date(time)
  const p = (n) => (n < 10 ? '0' + n : '' + n)
  ctx.fillStyle = 'rgba(255,255,255,0.5)'
  ctx.font = '400 22px "PingFang SC","Microsoft YaHei",sans-serif'
  ctx.fillText(
    `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`,
    PAD,
    footY + 42
  )

  return canvas.toDataURL('image/png')
}

export function downloadDataUrl(dataUrl, filename = '开盒结果.png') {
  const a = document.createElement('a')
  a.href = dataUrl
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}
