# -*- coding: utf-8 -*-
"""design/pages/*.html 生成器（仅 design 阶段使用，不参与 build）

把所有页面共用的 CSS / 侧栏 / 卡片骨架抽成函数，逐页只写内容区，
保证 14 张设计稿在视觉上完全一致（build 阶段 1:1 复刻）。
"""
import pathlib

OUT = pathlib.Path(__file__).parent / "pages"
OUT.mkdir(parents=True, exist_ok=True)

P = "#7A4DFF"
CSS = """
*{box-sizing:border-box;margin:0;padding:0}
:root{
  --primary:#7A4DFF;--primary-dark:#5B32D6;--primary-soft:#F1ECFF;
  --accent:#FFB020;--legend:#FF5E9C;--ok:#22B07D;--warn:#F0A32B;--danger:#F0455F;--info:#5C8DF6;
  --ink:#1E1B30;--text:#2B2542;--muted:#7B7594;--line:#EAE6F5;--bg:#F6F5FB;--surface:#fff;
  --r:12px;--r-lg:16px;--pill:999px;
  --shadow-sm:0 2px 8px rgba(40,26,90,.05);
  --shadow:0 8px 26px rgba(40,26,90,.08);
  --shadow-pop:0 16px 40px rgba(40,26,90,.16);
}
body{font-family:'HarmonyOS Sans SC','PingFang SC','Microsoft YaHei',system-ui,sans-serif;
  font-size:14px;line-height:22px;color:var(--text);background:var(--bg);-webkit-font-smoothing:antialiased}
a{text-decoration:none;color:inherit}
.mono{font-family:'JetBrains Mono',ui-monospace,Consolas,monospace}
.muted{color:var(--muted)}
svg{width:16px;height:16px;flex-shrink:0}
.row{display:flex;align-items:center;gap:10px}
.between{display:flex;align-items:center;justify-content:space-between}
.grow{flex:1}
.t12{font-size:12px}.t13{font-size:13px}.t16{font-size:16px;font-weight:600}
.t20{font-size:20px;font-weight:600}.t26{font-size:26px;font-weight:600}
/* 布局 */
.app{display:flex;min-height:100vh}
.side{width:232px;flex-shrink:0;padding:18px 0 64px;position:relative;color:#EDE9FF}
.side.a{background:linear-gradient(180deg,#17142A,#201B38)}
.side.o{background:linear-gradient(180deg,#2A1B4D,#3A2568)}
.side.w{background:linear-gradient(180deg,#0F2A2B,#14383A)}
.brand{display:flex;align-items:center;gap:9px;padding:0 18px 18px;font-weight:700;font-size:14px;color:#fff}
.brand .mk{width:28px;height:28px;border-radius:9px;display:grid;place-items:center;font-size:13px;
  background:rgba(255,255,255,.12)}
.grp{font-size:11px;letter-spacing:.08em;color:rgba(237,233,255,.45);padding:14px 20px 6px}
.nav{display:flex;align-items:center;gap:9px;height:42px;padding:0 20px;font-size:13.5px;
  color:rgba(237,233,255,.76);border-left:3px solid transparent}
.nav.on{background:rgba(255,255,255,.09);color:#fff;border-color:var(--accent)}
.side.a .nav.on{border-color:#8A7BFF}
.side.w .nav.on{border-color:#2FBF9C}
.nav svg{width:16px;height:16px;opacity:.9}
.main{flex:1;min-width:0;display:flex;flex-direction:column}
.topbar{height:58px;background:#fff;border-bottom:1px solid var(--line);display:flex;
  align-items:center;justify-content:space-between;padding:0 24px}
.content{flex:1;padding:18px 24px 24px;overflow:auto}
.crumb{font-size:13px;color:var(--muted)}
/* 卡片 */
.card{background:#fff;border:1px solid var(--line);border-radius:var(--r-lg);box-shadow:var(--shadow)}
.card+.card{margin-top:16px}
.card-head{height:52px;padding:0 18px;border-bottom:1px solid var(--line);display:flex;
  align-items:center;justify-content:space-between}
.card-head h3{font-size:16px;font-weight:600}
.card-body{padding:18px}
.grid{display:grid;gap:16px}
.g2{grid-template-columns:repeat(2,minmax(0,1fr))}
.g3{grid-template-columns:repeat(3,minmax(0,1fr))}
.g4{grid-template-columns:repeat(4,minmax(0,1fr))}
/* KPI */
.kpi{background:#fff;border:1px solid var(--line);border-radius:var(--r-lg);padding:15px 16px;
  box-shadow:var(--shadow-sm);position:relative}
.kpi .t{font-size:13px;color:var(--muted)}
.kpi .v{font-size:24px;font-weight:600;margin-top:6px;font-family:'JetBrains Mono',monospace}
.kpi .v span{font-size:12px;color:var(--muted);font-family:inherit;font-weight:400}
.kpi .ic{position:absolute;right:14px;top:14px;width:30px;height:30px;border-radius:9px;
  display:grid;place-items:center;background:rgba(122,77,255,.1);color:var(--primary)}
.kpi.warn .ic{background:rgba(240,163,43,.14);color:var(--warn)}
.kpi.ok .ic{background:rgba(34,176,125,.12);color:var(--ok)}
.kpi.danger .ic{background:rgba(240,69,95,.12);color:var(--danger)}
/* 按钮 */
.btn{height:34px;padding:0 18px;border-radius:10px;border:none;font-size:14px;cursor:pointer;
  background:var(--primary);color:#fff;display:inline-flex;align-items:center;gap:6px}
.btn.ghost{background:#fff;border:1px solid var(--line);color:var(--text)}
.btn.sm{height:28px;padding:0 12px;font-size:13px;border-radius:8px}
.btn.danger{background:var(--danger)}
/* 表格 */
table{width:100%;border-collapse:collapse}
th{height:44px;background:#FAF9FE;color:var(--muted);font-size:13px;font-weight:500;text-align:left;padding:0 14px}
th.r,td.r{text-align:right}
td{height:48px;font-size:13.5px;padding:0 14px;border-bottom:1px solid var(--line)}
tr:last-child td{border-bottom:none}
tbody tr:hover td{background:#FBFAFF}
.thumb{width:48px;height:36px;border-radius:6px;background:linear-gradient(135deg,#EDE7FF,#DCD1FF);
  display:grid;place-items:center;font-size:11px;color:#6C5CA8}
/* 标签 */
.tag{display:inline-flex;align-items:center;gap:5px;height:22px;padding:0 10px;border-radius:999px;
  font-size:12px;background:rgba(122,77,255,.1);color:var(--primary)}
.tag.ok{background:rgba(34,176,125,.12);color:var(--ok)}
.tag.warn{background:rgba(240,163,43,.14);color:#B77A12}
.tag.danger{background:rgba(240,69,95,.12);color:var(--danger)}
.tag.rare{background:rgba(255,176,32,.16);color:#B77A12}
.tag.legend{background:rgba(255,94,156,.14);color:#D63B77}
.dot{width:6px;height:6px;border-radius:50%;background:currentColor}
/* 分页 */
.pager{display:flex;justify-content:flex-end;align-items:center;gap:8px;padding:12px 18px;font-size:13px;color:var(--muted)}
.pager b{min-width:28px;height:28px;border-radius:8px;background:var(--primary);color:#fff;
  display:grid;place-items:center;font-weight:500}
.pager i{min-width:28px;height:28px;border-radius:8px;border:1px solid var(--line);background:#fff;
  display:grid;place-items:center;font-style:normal}
/* 门户 */
.pnav{height:66px;display:flex;align-items:center;justify-content:space-between;padding:0 40px;
  background:linear-gradient(90deg,#1B1036,#3B1D6B 60%,#54268F);color:#fff}
.pnav .links{display:flex;gap:26px;font-size:14px}
.pnav .links a{color:rgba(255,255,255,.7);padding:4px 0;border-bottom:2px solid transparent}
.pnav .links a.on{color:#fff;font-weight:600;border-color:var(--legend)}
.hero{position:relative;overflow:hidden;padding:38px 48px 74px;color:#fff;
  background:radial-gradient(900px 380px at 82% -30%,rgba(255,94,156,.45),transparent 60%),
             radial-gradient(700px 320px at 12% 120%,rgba(255,176,32,.35),transparent 62%),
             linear-gradient(115deg,#241048,#3D1C77 58%,#5B2AA0)}
.hero h1{font-size:34px;line-height:48px;font-weight:700;letter-spacing:.02em}
.hero p{margin-top:10px;color:rgba(255,255,255,.78);max-width:620px;line-height:24px}
.wrap{max-width:1260px;margin:0 auto;padding:0 40px 44px}
.lift{margin-top:-46px;position:relative;z-index:3}
/* 盲盒卡 */
.bgrid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:18px}
.bcard{background:#fff;border:1px solid var(--line);border-radius:16px;overflow:hidden;
  box-shadow:var(--shadow);transition:.2s}
.bcard .ph{height:176px;display:grid;place-items:center;font-size:12px;color:#7A6BAA;
  background:linear-gradient(140deg,#EFE9FF,#DED2FF 60%,#F6E6FF)}
.bcard .bd{padding:12px 14px 14px}
.bcard .nm{font-size:14px;font-weight:600;line-height:21px;height:42px;overflow:hidden}
.bcard .meta{display:flex;align-items:baseline;justify-content:space-between;margin-top:9px}
.price{color:#D6336C;font-size:17px;font-weight:600;font-family:'JetBrains Mono',monospace}
/* 概率条 */
.pbar{height:6px;border-radius:3px;background:#EFEBFA;overflow:hidden}
.pbar i{display:block;height:100%;background:linear-gradient(90deg,#7A4DFF,#A78BFA)}
.figcard{border:1px solid var(--line);border-radius:14px;padding:12px;background:#fff;position:relative}
.figcard.rare{border-color:rgba(255,176,32,.7);background:linear-gradient(180deg,#FFFCF3,#fff)}
.figcard.legend{border:1.5px solid rgba(255,94,156,.75);background:linear-gradient(180deg,#FFF5FA,#fff);
  box-shadow:0 0 0 2px rgba(255,94,156,.12),0 0 22px rgba(255,94,156,.18)}
.figcard .im{height:120px;border-radius:10px;display:grid;place-items:center;font-size:11px;color:#7A6BAA;
  background:linear-gradient(140deg,#F0EAFF,#DFD3FF)}
.figcard .nm{font-size:13px;font-weight:600;margin-top:9px}
/* 登录 */
.login{min-height:100vh;display:flex;background:#1B1036}
.login .left{flex:1;position:relative;padding:56px;display:flex;flex-direction:column;justify-content:space-between;
  color:#fff;background:
   radial-gradient(700px 400px at 70% 15%,rgba(255,94,156,.42),transparent 62%),
   radial-gradient(600px 360px at 20% 90%,rgba(255,176,32,.36),transparent 60%),
   linear-gradient(160deg,#241048,#431F80)}
.login .left:before{content:'';position:absolute;inset:0;background:rgba(20,10,45,.28)}
.login .left>*{position:relative;z-index:2}
.login .left h1{font-size:36px;line-height:50px;font-weight:700;letter-spacing:.04em}
.login .left p{margin-top:14px;color:rgba(255,255,255,.76);max-width:470px;line-height:26px}
.login .right{width:520px;background:#FFFDFF;display:flex;align-items:center;justify-content:center;padding:44px}
.login .form{width:340px}
.login h2{font-size:22px}
.login .sub{font-size:13px;color:var(--muted);margin:6px 0 24px}
.ipt{height:42px;border:1px solid var(--line);border-radius:10px;display:flex;align-items:center;
  gap:8px;padding:0 12px;color:var(--muted);margin-bottom:14px;background:#fff}
.ipt.focus{border-color:var(--primary);box-shadow:0 0 0 3px rgba(122,77,255,.16)}
.demo{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:22px}
.demo div{border:1px solid var(--line);border-radius:9px;padding:8px 10px;font-size:12px;color:var(--muted)}
.demo b{display:block;font-size:12.5px;color:var(--text);margin-bottom:2px}
/* 图表占位 */
.chart{height:100%;min-height:150px;border-radius:10px;display:grid;place-items:center;
  background:repeating-linear-gradient(0deg,#FBFAFF,#FBFAFF 1px,#F3F0FB 1px,#F3F0FB 28px);color:#B4ADCB;font-size:12px}
.dash{display:flex;flex-direction:column;gap:14px}
.dash .charts{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:14px}
.dash .charts .card .card-head{height:44px}
.dash .charts .card .card-body{height:186px;padding:8px 12px}
/* 星芒装饰 */
.spark{position:absolute;width:8px;height:8px;background:var(--accent);border-radius:50%;
  box-shadow:0 0 14px var(--accent)}
"""

def icon(name):
    return f'<svg><use href="../../icons.svg#{name}"/></svg>'

def side(kind, brand, groups, active):
    html = [f'<aside class="side {kind}"><div class="brand"><span class="mk">{brand[0]}</span>{brand[1]}</div>']
    for g, items in groups:
        html.append(f'<div class="grp">{g}</div>')
        for name, href, ic in items:
            on = ' on' if href == active else ''
            html.append(f'<a class="nav{on}" href="{href}">{icon(ic)}{name}</a>')
    html.append('</aside>')
    return ''.join(html)

def page(name, title, body, extra_css=""):
    html = f"""<!DOCTYPE html>
<html lang="zh-CN"><head><meta charset="utf-8"><title>{title} · 盲盒星球</title>
<style>{CSS}{extra_css}</style></head>
<body>{body}</body></html>"""
    (OUT / name).write_text(html, encoding="utf-8")

def admin_frame(kind, brand, groups, active, crumb, role_tag, content, role_class="tag"):
    return f"""<div class="app">
{side(kind, brand, groups, active)}
<div class="main">
  <div class="topbar">
    <div class="crumb">{crumb}</div>
    <div class="row">
      <span class="{role_class}">{role_tag}</span>
      <div class="thumb" style="width:30px;height:30px;border-radius:50%">头像</div>
      <span class="t13">林知夏</span>
      <a class="t13 muted" href="#">退出</a>
    </div>
  </div>
  <div class="content">{content}</div>
</div></div>"""

def kpi(t, v, unit="", cls="", ic="i-chart"):
    return f"""<div class="kpi {cls}"><div class="t">{t}</div>
<div class="v">{v}<span>{unit}</span></div><div class="ic">{icon(ic)}</div></div>"""

# ---------------- 菜单定义 ----------------
ADMIN = ("a", ("盲", "盲盒星球 · 平台管理"), [
    ("工作台", [("平台总览", "07-admin-dashboard.html", "i-dashboard")]),
    ("系统设置", [("用户管理", "08-admin-users.html", "i-users"),
                 ("角色管理", "09-admin-roles.html", "i-role"),
                 ("公告管理", "admin-notices.html", "i-bell"),
                 ("操作日志", "admin-logs.html", "i-log")]),
])
OPERATOR = ("o", ("运", "盲盒星球 · 运营台"), [
    ("工作台", [("运营看板", "10-operator-board.html", "i-dashboard")]),
    ("盲池配置", [("系列管理", "11-operator-series.html", "i-box"),
                 ("款式与概率", "operator-figures.html", "i-grid")]),
    ("风控", [("概率核对", "12-operator-probability.html", "i-percent")]),
    ("交易", [("兑换审核", "operator-exchanges.html", "i-swap"),
             ("端盒订单", "operator-orders.html", "i-cart")]),
])
WAREHOUSE = ("w", ("仓", "盲盒星球 · 仓储台"), [
    ("工作台", [("仓储看板", "warehouse-board.html", "i-dashboard")]),
    ("库存", [("库存同步", "13-warehouse-stock.html", "i-stock"),
             ("补货申请", "warehouse-replenish.html", "i-plus")]),
    ("履约", [("发货处理", "14-warehouse-shipments.html", "i-truck")]),
])

PLAYER_NAV = """<div class="pnav">
  <div class="row" style="gap:12px"><span style="width:30px;height:30px;border-radius:9px;display:grid;
    place-items:center;background:rgba(255,94,156,.24);color:#FF9EC0;font-size:13px">盲</span>
    <b style="font-size:15px;letter-spacing:.08em">盲盒星球 · BLINDBOX</b></div>
  <div class="links">
    <a class="on" href="02-player-home.html">抽盒大厅</a>
    <a href="03-player-series.html">系列详情</a>
    <a href="04-player-draw.html">开盒台</a>
    <a href="05-player-records.html">抽盒记录</a>
    <a href="06-player-collection.html">集卡进度</a>
  </div>
  <div class="row"><span class="t12" style="color:rgba(255,255,255,.66)">苏晚 · 玩家</span>
    <div class="thumb" style="width:28px;height:28px;border-radius:50%;background:rgba(255,255,255,.2);color:#fff">头</div>
  </div></div>"""

# ---------------- 01 登录 ----------------
page("01-login.html", "登录", f"""<div class="login">
  <div class="left">
    <div class="row" style="gap:10px"><span style="width:34px;height:34px;border-radius:10px;display:grid;
      place-items:center;background:rgba(255,94,156,.26);color:#FFC2D8">盲</span>
      <b style="letter-spacing:.1em">盲盒星球 BLINDBOX</b></div>
    <div>
      <h1>每一次开盒<br>都算得清</h1>
      <p>概率公开可查、库存实时对账、稀有款不虚标。潮玩盲盒抽盒与库存盲池管理系统，
      为玩家和商家提供同一份账本。</p>
      <div class="row" style="margin-top:26px;gap:22px">
        <div><div class="t26 mono" style="color:#FFB020">1000‰</div><div class="t12" style="color:rgba(255,255,255,.6)">概率总和校验</div></div>
        <div><div class="t26 mono" style="color:#FF9EC0">12</div><div class="t12" style="color:rgba(255,255,255,.6)">端盒不重复</div></div>
        <div><div class="t26 mono" style="color:#8AF0D0">7×24</div><div class="t12" style="color:rgba(255,255,255,.6)">库存联动</div></div>
      </div>
    </div>
    <div class="t12" style="color:rgba(255,255,255,.5)">© 2026 盲盒星球 · 毕业设计演示系统</div>
  </div>
  <div class="right"><div class="form">
    <h2>欢迎回来</h2>
    <div class="sub">登录后进入对应的玩家 / 运营 / 仓库工作台</div>
    <div class="ipt"><span class="t13">账号</span><span style="color:#2B2542">player01</span></div>
    <div class="ipt focus"><span class="t13">密码</span><span style="color:#2B2542">········</span></div>
    <div class="between" style="margin:4px 0 16px">
      <span class="t12 muted">☑ 记住我</span><span class="t12" style="color:var(--primary)">忘记密码？</span></div>
    <a class="btn" style="width:100%;height:42px;justify-content:center;letter-spacing:.2em" href="02-player-home.html">登 录</a>
    <div class="demo">
      <div><b>admin / admin123</b>平台管理员</div>
      <div><b>operator01 / 123456</b>运营</div>
      <div><b>wh01 / 123456</b>仓库</div>
      <div><b>player01 / 123456</b>玩家</div>
    </div>
  </div></div>
</div>""")

# ---------------- 02 玩家首页 ----------------
series = [("星球漫游者", "12 款 · 隐藏款 1", "59.00", "672.00", "8,420"),
          ("森林小精灵", "10 款 · 隐藏款 1", "49.00", "529.00", "5,110"),
          ("赛博猫猫", "12 款 · 隐藏款 1", "69.00", "790.00", "9,860"),
          ("甜品星球", "8 款 · 隐藏款 1", "45.00", "410.00", "3,240"),
          ("深海秘境", "10 款 · 隐藏款 1", "55.00", "620.00", "4,780"),
          ("复古街机厅", "12 款 · 隐藏款 1", "75.00", "859.00", "7,050"),
          ("云朵动物园", "8 款 · 隐藏款 1", "39.00", "359.00", "6,390"),
          ("国风瑞兽", "12 款 · 隐藏款 1", "89.00", "1,020.00", "11,200")]
cards = "".join(f"""<a class="bcard" href="03-player-series.html">
  <div class="ph">系列封面 · {n}</div>
  <div class="bd"><div class="nm">{n}</div>
    <div class="t12 muted" style="margin-top:4px">{meta}</div>
    <div class="meta"><span class="price">¥{price}</span><span class="t12 muted">{sold} 已抽</span></div>
  </div></a>""" for n, meta, price, box, sold in series)

page("02-player-home.html", "抽盒大厅", f"""{PLAYER_NAV}
<div class="hero">
  <div class="wrap" style="padding:0">
    <div class="row" style="gap:8px"><span class="tag" style="background:rgba(255,255,255,.16);color:#fff">
      今日上新 · 星球漫游者 第 4 弹</span><span class="tag legend">隐藏款概率 1.0‰</span></div>
    <h1 style="margin-top:14px">抽一盒，赌一次心跳</h1>
    <p>全系列概率实时公示，抽中即锁库存，重复款可换积分或指定普通款。
       端盒 12 款保证不重复，集齐一套解锁成就。</p>
    <div class="row" style="margin-top:22px;gap:12px">
      <a class="btn" style="height:38px;border-radius:999px;background:#FF5E9C" href="04-player-draw.html">立即开盒</a>
      <a class="btn ghost" style="height:38px;border-radius:999px;background:rgba(255,255,255,.12);
        border:1px solid rgba(255,255,255,.32);color:#fff" href="03-player-series.html">查看概率公示</a>
    </div>
  </div>
</div>
<div class="wrap">
  <div class="grid g4 lift">
    {kpi("我的盲盒", "126", "盒", "ic=i-box")}
    {kpi("已集系列", "3", "/ 12", "ok", "i-cards")}
    {kpi("重复款", "18", "件", "warn", "i-swap")}
    {kpi("可用积分", "2,860", "分", "", "i-spark")}
  </div>
  <div class="between" style="margin:28px 0 14px">
    <div><div class="t20">在售系列</div><div class="t13 muted" style="margin-top:4px">
      共 8 个系列在售，售罄款已从随机池剔除</div></div>
    <div class="row"><span class="tag">按热度</span><span class="tag" style="background:#F4F2FB;color:var(--muted)">按上新</span>
      <span class="tag" style="background:#F4F2FB;color:var(--muted)">价格</span></div>
  </div>
  <div class="bgrid">{cards}</div>
  <div class="card" style="margin-top:22px"><div class="card-body between">
    <div><div class="t16">集卡成就</div><div class="t13 muted" style="margin-top:6px">
      集齐「森林小精灵」全部 10 款可兑换限定徽章；集齐 3 个系列解锁端盒保底券</div></div>
    <a class="btn ghost" href="06-player-collection.html">查看进度</a>
  </div></div>
</div>""")

# ---------------- 03 系列详情 ----------------
figs = [("星轨领航员", 1, 100, 132, 400), ("陨石工兵", 1, 100, 96, 400),
        ("轨道清道夫", 1, 100, 64, 400), ("月面测绘师", 1, 100, 88, 400),
        ("曲速信使", 1, 100, 12, 400), ("深空厨师", 1, 100, 140, 400),
        ("黑洞观测员", 1, 100, 76, 400), ("彗星邮差", 1, 100, 54, 400),
        ("空间站园丁", 1, 100, 108, 400), ("虫洞守门人", 2, 45, 26, 400),
        ("星云织者", 2, 45, 18, 400), ("银河漫游者·隐藏", 3, 10, 0, 400)]
frows = "".join(f"""<div class="figcard {'legend' if r==3 else 'rare' if r==2 else ''}">
  <div class="im">款式图 · {n}</div>
  <div class="between" style="margin-top:8px"><span class="nm">{n}</span>
    <span class="tag {'legend' if r==3 else 'rare' if r==2 else ''}">
      <span class="dot"></span>{'普通' if r==1 else '稀有' if r==2 else '隐藏'}</span></div>
  <div class="between" style="margin-top:8px">
    <span class="mono t13" style="color:{'#D63B77' if r==3 else '#B77A12' if r==2 else '#2B2542'}">{p}‰</span>
    <span class="t12 {'muted' if s>0 else ''}" style="{'color:var(--danger)' if s==0 else ''}">
      {'售罄 · 已移出随机池' if s==0 else '库存 '+str(s)}</span></div>
</div>""" for n, r, p, s, _ in figs)

page("03-player-series.html", "系列详情", f"""{PLAYER_NAV}
<div class="hero" style="padding:32px 48px 60px">
  <div class="wrap" style="padding:0"><div class="row" style="gap:22px;align-items:flex-start">
    <div style="width:150px;height:150px;border-radius:16px;display:grid;place-items:center;
      background:rgba(255,255,255,.14);font-size:12px;color:rgba(255,255,255,.72)">系列封面</div>
    <div class="grow">
      <div class="row" style="gap:8px"><span class="tag" style="background:rgba(255,255,255,.16);color:#fff">在售</span>
        <span class="tag legend">第 4 弹</span></div>
      <h1 style="font-size:28px;line-height:40px;margin-top:10px">星球漫游者 STAR WANDERER</h1>
      <p style="margin-top:8px">12 款常规造型 + 1 款隐藏。整系列概率总和 1000‰，
        隐藏款 10‰，稀有款各 45‰。售罄款式自动移出随机池，剩余概率按比例重算。</p>
      <div class="row" style="margin-top:18px;gap:26px">
        <div><div class="t12" style="color:rgba(255,255,255,.6)">单抽价</div>
          <div class="t20 mono" style="color:#FFB020">¥59.00</div></div>
        <div><div class="t12" style="color:rgba(255,255,255,.6)">端盒价（12 款不重复）</div>
          <div class="t20 mono" style="color:#FFB020">¥672.00</div></div>
        <div><div class="t12" style="color:rgba(255,255,255,.6)">已抽</div>
          <div class="t20 mono">8,420 <span class="t12">盒</span></div></div>
      </div>
      <div class="row" style="margin-top:20px;gap:12px">
        <a class="btn" style="height:38px;border-radius:999px;background:#FF5E9C" href="04-player-draw.html">单抽</a>
        <a class="btn ghost" style="height:38px;border-radius:999px;background:rgba(255,255,255,.12);
          border:1px solid rgba(255,255,255,.32);color:#fff" href="04-player-draw.html">十连抽</a>
        <a class="btn ghost" style="height:38px;border-radius:999px;background:rgba(255,255,255,.12);
          border:1px solid rgba(255,255,255,.32);color:#fff" href="05-player-records.html">端盒购买</a>
      </div>
    </div>
  </div></div>
</div>
<div class="wrap lift">
  <div class="card"><div class="card-head"><h3>款式与概率公示</h3>
    <span class="t12 muted">共 12 款 · 概率单位 ‰（千分比）· 数据实时同步库存</span></div>
    <div class="card-body">
      <div class="grid g4" style="gap:14px">{frows}</div>
    </div>
    <div class="pager">共 12 条 <i>1</i><b>1</b><i>›</i></div>
  </div>
  <div class="card"><div class="card-head"><h3>我的收集进度</h3>
    <span class="tag ok">已集 9 / 12</span></div>
    <div class="card-body">
      <div class="pbar"><i style="width:75%"></i></div>
      <div class="t13 muted" style="margin-top:10px">
        还差「虫洞守门人」「星云织者」「银河漫游者·隐藏」，集齐可兑换端盒保底券。</div>
    </div>
  </div>
</div>""")

# ---------------- 04 开盒台 ----------------
draw = [("星轨领航员", 1, 100, "第 1 张"), ("深空厨师", 1, 100, "第 2 张"),
        ("虫洞守门人", 2, 45, "第 3 张 · 稀有"), ("轨道清道夫", 1, 100, "第 4 张"),
        ("月面测绘师", 1, 100, "第 5 张"), ("银河漫游者·隐藏", 3, 10, "第 6 张 · 隐藏"),
        ("陨石工兵", 1, 100, "第 7 张"), ("曲速信使", 1, 100, "第 8 张"),
        ("彗星邮差", 1, 100, "第 9 张"), ("空间站园丁", 1, 100, "第 10 张")]
dcards = "".join(f"""<div class="figcard {'legend' if r==3 else 'rare' if r==2 else ''}"
  style="{'transform:scale(1.06)' if r==3 else ''}">
  <div class="im" style="height:132px">结果图 · {n}</div>
  <div class="between" style="margin-top:8px"><span class="nm">{n}</span>
    <span class="mono t12">{p}‰</span></div>
  <div class="t12 muted" style="margin-top:4px">{c}</div>
</div>""" for n, r, p, c in draw)

page("04-player-draw.html", "开盒台", f"""{PLAYER_NAV}
<div class="wrap" style="padding-top:26px">
  <div class="between" style="margin-bottom:14px">
    <div class="crumb">抽盒大厅 / 星球漫游者 / 开盒台</div>
    <div class="row"><span class="tag">余额 ¥328.00</span><span class="tag ok">积分 2,860</span></div>
  </div>
  <div class="card">
    <div class="card-head"><h3>十连结果 · 逐张揭晓</h3>
      <div class="row"><span class="tag legend">隐藏款 ×1</span><span class="tag rare">稀有 ×1</span>
        <span class="t12 muted">概率快照已保存，可在记录页核对</span></div></div>
    <div class="card-body">
      <div class="grid" style="grid-template-columns:repeat(5,minmax(0,1fr));gap:14px">{dcards}</div>
      <div class="between" style="margin-top:18px;padding-top:16px;border-top:1px dashed var(--line)">
        <div class="t13 muted">本次消耗 ¥590.00 · 库存已锁定扣减 · 重复款可在「重复款兑换」处理</div>
        <div class="row"><a class="btn ghost" href="05-player-records.html">保存并查看记录</a>
          <a class="btn" style="background:#FF5E9C" href="06-player-collection.html">查看集卡进度</a></div>
      </div>
    </div>
  </div>
  <div class="grid g3" style="margin-top:16px">
    <div class="card"><div class="card-head"><h3>抽取参数</h3></div><div class="card-body">
      <div class="between t13" style="padding:6px 0"><span class="muted">系列</span><span>星球漫游者</span></div>
      <div class="between t13" style="padding:6px 0"><span class="muted">数量</span><span class="mono">10 抽</span></div>
      <div class="between t13" style="padding:6px 0"><span class="muted">单价 / 合计</span>
        <span class="mono">¥59.00 / ¥590.00</span></div>
      <div class="between t13" style="padding:6px 0"><span class="muted">随机池款数</span>
        <span class="mono">11 / 12（1 款售罄）</span></div>
    </div></div>
    <div class="card"><div class="card-head"><h3>概率重算说明</h3></div><div class="card-body">
      <div class="t13 muted" style="line-height:24px">隐藏款「银河漫游者」库存为 0 时不再进入随机池，
        其 10‰ 按比例分摊到其余 11 款。本次抽取前 11 款按 100/990、45/990 归一化，
        快照中记录的是<b>归一化后</b>的实际概率。</div>
    </div></div>
    <div class="card"><div class="card-head"><h3>下一步</h3></div><div class="card-body">
      <div class="row" style="margin-bottom:12px">{icon('i-swap')}<span class="t13">有 3 件重复款，可换 90 积分</span></div>
      <div class="row" style="margin-bottom:12px">{icon('i-cards')}<span class="t13">本系列进度 9/12，差 3 款</span></div>
      <div class="row">{icon('i-cart')}<span class="t13">端盒购买 12 款保证不重复</span></div>
    </div></div>
  </div>
</div>""")

# ---------------- 05 抽盒记录 ----------------
recs = [("BB20261028093012", "星球漫游者", "银河漫游者·隐藏", 3, "10.0000", "2026-10-28 09:30:12", "已发货"),
        ("BB20261026181204", "赛博猫猫", "霓虹义体猫", 2, "45.0000", "2026-10-26 18:12:04", "已发货"),
        ("BB20261024104455", "星球漫游者", "星轨领航员", 1, "100.0000", "2026-10-24 10:44:55", "待兑换"),
        ("BB20261020163320", "国风瑞兽", "麒麟·隐藏", 3, "10.0000", "2026-10-20 16:33:20", "已发货"),
        ("BB20261018110233", "森林小精灵", "苔藓小鹿", 1, "128.0000", "2026-10-18 11:02:33", "待发货"),
        ("BB20261015204511", "深海秘境", "灯笼鮟鱇", 1, "128.0000", "2026-10-15 20:45:11", "已发货"),
        ("BB20261012193002", "复古街机厅", "像素勇者", 2, "45.0000", "2026-10-12 19:30:02", "已发货"),
        ("BB20261008154440", "甜品星球", "熔岩布丁", 1, "150.0000", "2026-10-08 15:44:40", "已发货"),
        ("BB20261004102318", "云朵动物园", "棉花长颈鹿", 1, "150.0000", "2026-10-04 10:23:18", "已发货"),
        ("BB20260928091107", "星球漫游者", "虫洞守门人", 2, "45.0000", "2026-09-28 09:11:07", "已发货")]
rrows = "".join(f"""<tr><td class="mono">{no}</td><td>{s}</td>
  <td><div class="row"><div class="thumb" style="width:34px;height:26px"></div>{f}</div></td>
  <td><span class="tag {'legend' if r==3 else 'rare' if r==2 else ''}"><span class="dot"></span>
    {'普通' if r==1 else '稀有' if r==2 else '隐藏'}</span></td>
  <td class="r mono">{p}‰</td><td class="mono">{t}</td>
  <td><span class="tag {'ok' if st=='已发货' else 'warn' if st=='待发货' else ''}">{st}</span></td>
  <td class="r"><a class="t13" style="color:var(--primary)" href="#">详情</a>
    <a class="t13" style="color:var(--danger);margin-left:10px" href="#">兑换</a></td></tr>""" for no, s, f, r, p, t, st in recs)

page("05-player-records.html", "我的抽盒记录", f"""{PLAYER_NAV}
<div class="wrap" style="padding-top:24px">
  <div class="grid g4">
    {kpi("累计抽盒", "126", "盒", "", "i-box")}
    {kpi("含隐藏款", "3", "次", "", "i-spark")}
    {kpi("重复款", "18", "件", "warn", "i-swap")}
    {kpi("累计消费", "7,432.00", "元", "ok", "i-cart")}
  </div>
  <div class="card" style="margin-top:16px">
    <div class="card-head"><h3>抽盒记录</h3>
      <div class="row"><select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
        <option>全部系列</option></select>
        <select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
        <option>全部稀有度</option></select>
        <a class="btn sm" href="#">查询</a></div></div>
    <table><thead><tr><th>记录号</th><th>系列</th><th>抽中款式</th><th>稀有度</th>
      <th class="r">概率快照</th><th>抽取时间</th><th>状态</th><th class="r">操作</th></tr></thead>
      <tbody>{rrows}</tbody></table>
    <div class="pager">共 126 条 <i>‹</i><b>1</b><i>2</i><i>3</i><i>›</i> 10 条/页</div>
  </div>
</div>""")

# ---------------- 06 集卡进度 ----------------
pg = [("星球漫游者", 12, 9, "75%"), ("森林小精灵", 10, 10, "100%"), ("赛博猫猫", 12, 7, "58%"),
      ("甜品星球", 8, 8, "100%"), ("深海秘境", 10, 6, "60%"), ("复古街机厅", 12, 4, "33%")]
pgs = "".join(f"""<div class="card" style="margin:0"><div class="card-body">
  <div class="between"><div class="t16">{n}</div>
    <span class="tag {'ok' if done==total else ''}">{done} / {total}</span></div>
  <div class="pbar" style="margin:12px 0 10px"><i style="width:{pct}"></i></div>
  <div class="t12 muted">{'已集齐，可兑换端盒保底券' if done==total else '还差 '+str(total-done)+' 款'}</div>
</div></div>""" for n, total, done, pct in pg)

page("06-player-collection.html", "集卡进度", f"""{PLAYER_NAV}
<div class="wrap" style="padding-top:24px">
  <div class="between" style="margin-bottom:14px">
    <div><div class="t20">我的集卡进度</div>
      <div class="t13 muted" style="margin-top:4px">按系列统计已集款式，集齐可申请端盒保底或成就奖励</div></div>
    <div class="row"><a class="btn ghost" href="#">申请端盒保底</a></div>
  </div>
  <div class="grid g3">{pgs}</div>
  <div class="card" style="margin-top:16px">
    <div class="card-head"><h3>「星球漫游者」明细</h3><span class="t12 muted">已集 9 / 12</span></div>
    <div class="card-body"><div class="grid" style="grid-template-columns:repeat(6,minmax(0,1fr));gap:12px">
      {''.join(f'''<div class="figcard" style="{'opacity:.45' if miss else ''}">
        <div class="im" style="height:92px">款式图</div>
        <div class="nm">{nm}</div>
        <div class="t12" style="margin-top:4px;color:{'var(--muted)' if miss else 'var(--ok)'}">
          {'未集' if miss else '已集'}</div></div>'''
        for nm, miss in [("星轨领航员",0),("陨石工兵",0),("轨道清道夫",0),("月面测绘师",0),
                         ("曲速信使",0),("深空厨师",0),("黑洞观测员",1),("彗星邮差",0),
                         ("空间站园丁",0),("虫洞守门人",0),("星云织者",1),("银河漫游者",1)])}
    </div></div>
  </div>
</div>""")

# ---------------- 07 管理员总览 ----------------
charts = [("抽盒趋势（近 6 个月）", "折线"), ("系列销量 TOP", "横向条"), ("稀有度分布", "环形"),
          ("库存告警", "柱状"), ("兑换类型占比", "饼图"), ("端盒 vs 单抽", "迷你环")]
ch = "".join(f"""<div class="card"><div class="card-head"><h3 class="t13">{n}</h3>
  <span class="t12 muted">{t}</span></div><div class="card-body"><div class="chart">ECharts · {t}</div></div></div>"""
             for n, t in charts)

page("07-admin-dashboard.html", "平台总览", admin_frame(*ADMIN, "07-admin-dashboard.html",
    "平台总览", "平台管理员", f"""<div class="dash">
  <div class="grid g4">
    {kpi("注册用户", "1,286", "人", "", "i-users")}
    {kpi("今日抽盒", "3,412", "盒", "ok", "i-box")}
    {kpi("库存预警款", "17", "款", "warn", "i-stock")}
    {kpi("待发货订单", "42", "单", "danger", "i-truck")}
  </div>
  <div class="charts">{ch}</div>
</div>"""))

# ---------------- 08 用户管理 ----------------
users = [("苏晚", "player01", "玩家", "138****2201", 1, "2026-05-12 09:20:11"),
         ("林知夏", "operator01", "运营", "139****8842", 1, "2026-05-12 10:02:45"),
         ("陈海", "wh01", "仓库", "137****6610", 1, "2026-05-14 08:41:20"),
         ("周予安", "player02", "玩家", "158****3320", 1, "2026-06-03 21:12:09"),
         ("顾星野", "player03", "玩家", "186****7745", 0, "2026-06-18 13:55:31"),
         ("许清和", "operator02", "运营", "135****9911", 1, "2026-07-02 11:07:58"),
         ("沈砚", "wh02", "仓库", "188****2244", 1, "2026-07-21 16:30:12"),
         ("温言", "player04", "玩家", "150****8833", 1, "2026-08-09 19:44:02")]
urows = "".join(f"""<tr><td>{n}</td><td class="mono">{u}</td>
  <td><span class="tag {'ok' if r=='玩家' else 'warn' if r=='运营' else ''}">{r}</span></td>
  <td class="mono">{p}</td>
  <td><span class="tag {'ok' if st else 'danger'}"><span class="dot"></span>{'正常' if st else '禁用'}</span></td>
  <td class="mono">{t}</td>
  <td class="r"><a class="t13" style="color:var(--primary)" href="#">{'禁用' if st else '启用'}</a>
    <a class="t13" style="color:var(--primary);margin-left:10px" href="#">重置密码</a></td></tr>"""
                   for n, u, r, p, st, t in users)

page("08-admin-users.html", "用户管理", admin_frame(*ADMIN, "08-admin-users.html",
    "系统设置 / 用户管理", "平台管理员", f"""<div class="card">
  <div class="card-head"><h3>用户列表</h3>
    <div class="row"><select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
      <option>全部角色</option><option>玩家</option><option>运营</option><option>仓库</option></select>
      <div class="ipt" style="height:34px;margin:0;width:200px">搜索账号 / 姓名</div>
      <a class="btn sm" href="#">查询</a></div></div>
  <table><thead><tr><th>姓名</th><th>账号</th><th>角色</th><th>手机号</th><th>状态</th>
    <th>创建时间</th><th class="r">操作</th></tr></thead><tbody>{urows}</tbody></table>
  <div class="pager">共 1,286 条 <i>‹</i><b>1</b><i>2</i><i>3</i><i>…</i><i>›</i> 10 条/页</div>
</div>"""))

# ---------------- 09 角色管理 ----------------
roles = [("ADMIN", "平台管理员", "全部权限点", "系统内置"),
         ("OPERATOR", "运营", "系列、款式、概率、兑换、订单", "系统内置"),
         ("WAREHOUSE", "仓库", "库存、补货、发货", "系统内置"),
         ("PLAYER", "玩家", "抽盒、兑换、集卡、端盒", "系统内置")]
rrows2 = "".join(f"""<tr><td class="mono">{c}</td><td>{n}</td><td class="muted">{p}</td>
  <td><span class="tag">{rm}</span></td>
  <td class="r"><a class="t13" style="color:var(--primary)" href="#">分配菜单</a>
    <a class="t13" style="color:var(--primary);margin-left:10px" href="#">权限点</a></td></tr>"""
                  for c, n, p, rm in roles)

menu_tree = """<div style="border:1px solid var(--line);border-radius:12px;padding:12px 16px">
<div class="t13" style="margin-bottom:8px">☑ 运营看板</div>
<div class="t13" style="margin-bottom:8px">☑ 盲池配置 <span class="t12 muted">（系列管理 / 款式与概率）</span></div>
<div class="t13" style="margin-bottom:8px">☑ 概率核对</div>
<div class="t13" style="margin-bottom:8px">☑ 兑换审核</div>
<div class="t13" style="margin-bottom:8px">☑ 端盒订单</div>
<div class="t13 muted">☐ 库存同步 <span class="t12">（仓库专属，不分配给运营）</span></div>
</div>"""

page("09-admin-roles.html", "角色管理", admin_frame(*ADMIN, "09-admin-roles.html",
    "系统设置 / 角色管理", "平台管理员", f"""<div class="grid" style="grid-template-columns:1.5fr 1fr">
  <div class="card" style="margin:0"><div class="card-head"><h3>角色列表</h3>
    <span class="t12 muted">「菜单管理」不出现在分配树中</span></div>
    <table><thead><tr><th>编码</th><th>角色名</th><th>权限点</th><th>来源</th><th class="r">操作</th></tr></thead>
      <tbody>{rrows2}</tbody></table>
    <div class="pager">共 4 条</div></div>
  <div class="card" style="margin:0"><div class="card-head"><h3>为「运营」分配菜单</h3></div>
    <div class="card-body">{menu_tree}
      <div class="row" style="margin-top:14px;justify-content:flex-end">
        <a class="btn ghost sm" href="#">重置</a><a class="btn sm" href="#">保存</a></div>
    </div></div>
</div>"""))

# ---------------- 10 运营看板 ----------------
op_charts = [("近 30 天抽盒量", "折线"), ("系列库存水位", "柱状"), ("稀有权重占比", "环形"),
             ("兑换申请趋势", "面积"), ("端盒转化", "漏斗"), ("热门款式", "条形")]
och = "".join(f"""<div class="card"><div class="card-head"><h3 class="t13">{n}</h3>
  <span class="t12 muted">{t}</span></div><div class="card-body"><div class="chart">ECharts · {t}</div></div></div>"""
              for n, t in op_charts)

page("10-operator-board.html", "运营看板", admin_frame(*OPERATOR, "10-operator-board.html",
    "工作台 / 运营看板", "运营", f"""<div class="dash">
  <div class="grid g4">
    {kpi("在售系列", "8", "个", "", "i-box")}
    {kpi("本月抽盒", "18,640", "盒", "ok", "i-chart")}
    {kpi("概率待校验", "2", "系列", "warn", "i-percent")}
    {kpi("待审兑换", "23", "单", "danger", "i-swap")}
  </div>
  <div class="charts">{och}</div>
</div>"""))

# ---------------- 11 系列管理 ----------------
srows = "".join(f"""<tr><td><div class="row"><div class="thumb"></div>
    <div><div>{n}</div><div class="t12 muted">{c} 款 · 隐藏 1 款</div></div></div></td>
  <td class="r mono">¥{p}</td><td class="r mono">¥{b}</td><td class="r mono">{s}‰</td>
  <td class="r mono">{stock}</td>
  <td><span class="tag {'ok' if st=='在售' else 'danger'}"><span class="dot"></span>{st}</span></td>
  <td class="mono">{t}</td>
  <td class="r"><a class="t13" style="color:var(--primary)" href="#">编辑</a>
    <a class="t13" style="color:var(--primary);margin-left:10px" href="11-operator-series.html">款式</a>
    <a class="t13" style="color:var(--danger);margin-left:10px" href="#">下架</a></td></tr>"""
                  for n, c, p, b, s, stock, st, t in [
    ("星球漫游者", 12, "59.00", "672.00", 1000, "4,286", "在售", "2026-05-18 10:20"),
    ("森林小精灵", 10, "49.00", "529.00", 1000, "2,914", "在售", "2026-06-02 14:11"),
    ("赛博猫猫", 12, "69.00", "790.00", 1000, "3,570", "在售", "2026-06-24 09:32"),
    ("甜品星球", 8, "45.00", "410.00", 1000, "1,206", "在售", "2026-07-08 16:45"),
    ("深海秘境", 10, "55.00", "620.00", 1000, "2,088", "在售", "2026-07-30 11:05"),
    ("复古街机厅", 12, "75.00", "859.00", 1000, "3,144", "在售", "2026-08-12 15:20"),
    ("云朵动物园", 8, "39.00", "359.00", 1000, "1,842", "在售", "2026-09-01 10:00"),
    ("国风瑞兽", 12, "89.00", "1,020.00", 1000, "4,012", "在售", "2026-09-20 13:38"),
    ("午夜便利店", 10, "65.00", "740.00", 1000, "0", "下架", "2026-04-11 09:15")])

page("11-operator-series.html", "系列管理", admin_frame(*OPERATOR, "11-operator-series.html",
    "盲池配置 / 系列管理", "运营", f"""<div class="card">
  <div class="card-head"><h3>盲盒系列</h3>
    <div class="row"><div class="ipt" style="height:34px;margin:0;width:200px">搜索系列名</div>
      <select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
        <option>全部状态</option><option>在售</option><option>下架</option></select>
      <a class="btn sm" href="#">查询</a>
      <a class="btn sm" style="background:var(--primary)" href="#">+ 新建系列</a></div></div>
  <table><thead><tr><th>系列</th><th class="r">单抽价</th><th class="r">端盒价</th>
    <th class="r">概率合计</th><th class="r">总库存</th><th>状态</th><th>创建时间</th>
    <th class="r">操作</th></tr></thead><tbody>{srows}</tbody></table>
  <div class="pager">共 9 条 <i>1</i><b>1</b></div>
</div>"""))

# ---------------- 12 概率核对 ----------------
prange = [("星轨领航员", 100, "9.84%", "121", "12.1%"), ("陨石工兵", 100, "9.84%", "118", "11.8%"),
          ("轨道清道夫", 100, "9.84%", "126", "12.6%"), ("月面测绘师", 100, "9.84%", "112", "11.2%"),
          ("曲速信使", 100, "9.84%", "124", "12.4%"), ("深空厨师", 100, "9.84%", "109", "10.9%"),
          ("黑洞观测员", 100, "9.84%", "132", "13.2%"), ("彗星邮差", 100, "9.84%", "96", "9.6%"),
          ("空间站园丁", 100, "9.84%", "103", "10.3%"), ("虫洞守门人", 45, "4.55%", "41", "4.1%"),
          ("星云织者", 45, "4.55%", "38", "3.8%"), ("银河漫游者·隐藏", 10, "—", "0", "0%")]
def dev(tp, ap):
    """偏差判定：售罄款（理论显示 —）不参与比较"""
    try:
        d = abs(float(ap.strip('%')) - float(tp.strip('%')))
    except ValueError:
        return "ok", "已剔除"
    return ("ok", "偏差可控") if d < 2.2 else ("warn", "关注")


prow = "".join(f"""<tr><td>{n}</td><td class="r mono">{th}‰</td><td class="r mono">{tp}</td>
  <td class="r mono">{ac}</td><td class="r mono">{ap}</td>
  <td class="r"><span class="tag {dev(tp, ap)[0]}">{dev(tp, ap)[1]}</span></td></tr>"""
               for n, th, tp, ac, ap in prange)

page("12-operator-probability.html", "概率核对", admin_frame(*OPERATOR, "12-operator-probability.html",
    "风控 / 概率核对", "运营", f"""<div class="grid g4">
  {kpi("概率合计", "1000", "‰", "ok", "i-percent")}
  {kpi("随机池款数", "11", "/ 12", "", "i-grid")}
  {kpi("样本量", "1,000", "抽", "", "i-chart")}
  {kpi("最大偏差", "1.6", "个百分点", "warn", "i-spark")}
</div>
<div class="card" style="margin-top:16px"><div class="card-head">
  <h3>星球漫游者 · 理论 vs 实际</h3>
  <div class="row"><select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
    <option>星球漫游者</option></select><a class="btn sm" href="#">重新抽样</a></div></div>
  <table><thead><tr><th>款式</th><th class="r">配置概率</th><th class="r">归一化后</th>
    <th class="r">实际命中</th><th class="r">实际占比</th><th class="r">判定</th></tr></thead>
    <tbody>{prow}</tbody></table>
  <div class="pager">共 12 条</div>
</div>
<div class="card"><div class="card-body t13 muted" style="line-height:24px">
  <b style="color:var(--text)">核对口径：</b>「归一化后」= 配置概率 ÷ 随机池概率合计（售罄款已剔除），
  与实际占比对比，偏差 ≤ 2 个百分点视为正常波动。抽盒记录中保存的是<b>归一化后</b>的概率快照，
  因此事后核对可直接复算，不会因后续改概率而对不上账。
</div></div>"""))

# ---------------- 13 库存同步 ----------------
stocks = [("星球漫游者", "星轨领航员", 132, 400, "充足", "2026-10-30 09:12"),
          ("星球漫游者", "陨石工兵", 96, 400, "充足", "2026-10-30 09:12"),
          ("星球漫游者", "曲速信使", 12, 400, "偏低", "2026-10-31 14:20"),
          ("赛博猫猫", "霓虹义体猫", 4, 300, "告警", "2026-10-31 16:02"),
          ("赛博猫猫", "机械耳猫", 0, 300, "售罄", "2026-10-31 16:02"),
          ("甜品星球", "熔岩布丁", 8, 200, "告警", "2026-10-29 11:40"),
          ("国风瑞兽", "麒麟·隐藏", 0, 50, "售罄", "2026-10-28 18:33"),
          ("深海秘境", "灯笼鮟鱇", 62, 260, "充足", "2026-10-27 10:05")]
srow = "".join(f"""<tr><td>{s}</td><td>{f}</td><td class="r mono">{cur}</td><td class="r mono">{safe}</td>
  <td class="r"><div class="pbar" style="width:90px;margin-left:auto"><i style="width:{min(100,cur*100//max(safe,1))}%"></i></div></td>
  <td><span class="tag {'ok' if lv=='充足' else 'warn' if lv=='偏低' else 'danger'}">
    <span class="dot"></span>{lv}</span></td>
  <td class="mono">{t}</td>
  <td class="r"><a class="t13" style="color:var(--primary)" href="#">同步</a>
    <a class="t13" style="color:var(--primary);margin-left:10px" href="#">补货</a></td></tr>"""
               for s, f, cur, safe, lv, t in stocks)

page("13-warehouse-stock.html", "库存同步", admin_frame(*WAREHOUSE, "13-warehouse-stock.html",
    "库存 / 库存同步", "仓库", f"""<div class="grid g4">
  {kpi("在库总件数", "24,612", "件", "", "i-stock")}
  {kpi("库存告警", "17", "款", "warn", "i-bell")}
  {kpi("售罄款", "5", "款", "danger", "i-box")}
  {kpi("今日出库", "1,284", "件", "ok", "i-truck")}
</div>
<div class="card" style="margin-top:16px"><div class="card-head"><h3>款式库存</h3>
  <div class="row"><select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
    <option>全部系列</option></select>
    <select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
    <option>全部水位</option><option>告警</option><option>售罄</option></select>
    <a class="btn sm" href="#">查询</a>
    <a class="btn sm" style="background:#2FBF9C" href="#">批量同步</a></div></div>
  <table><thead><tr><th>系列</th><th>款式</th><th class="r">当前库存</th><th class="r">安全水位</th>
    <th class="r">水位</th><th>状态</th><th>最后同步</th><th class="r">操作</th></tr></thead>
    <tbody>{srow}</tbody></table>
  <div class="pager">共 106 条 <i>‹</i><b>1</b><i>2</i><i>›</i> 10 条/页</div>
</div>"""))

# ---------------- 14 发货处理 ----------------
ships = [("SO20261031001", "苏晚", "星球漫游者 ×10", 590.00, "待发货", "2026-10-31 09:12"),
         ("SO20261031002", "周予安", "赛博猫猫 ×3", 207.00, "待发货", "2026-10-31 10:40"),
         ("SO20261030008", "顾星野", "国风瑞兽 端盒", 1020.00, "已发货", "2026-10-30 15:22"),
         ("SO20261030004", "温言", "甜品星球 ×5", 225.00, "已发货", "2026-10-30 11:05"),
         ("SO20261029011", "苏晚", "深海秘境 ×2", 110.00, "已签收", "2026-10-29 19:31")]
shiprow = "".join(f"""<tr><td class="mono">{no}</td><td>{u}</td><td>{g}</td>
  <td class="r mono">¥{a:,.2f}</td>
  <td><span class="tag {'warn' if st=='待发货' else 'ok' if st=='已发货' else ''}">
    <span class="dot"></span>{st}</span></td><td class="mono">{t}</td>
  <td class="r">{'<a class="btn sm" style="background:#2FBF9C" href="#">发货</a>' if st=='待发货'
    else '<a class="t13" style="color:var(--primary)" href="#">物流</a>'}</td></tr>"""
                  for no, u, g, a, st, t in ships)

page("14-warehouse-shipments.html", "发货处理", admin_frame(*WAREHOUSE, "14-warehouse-shipments.html",
    "履约 / 发货处理", "仓库", f"""<div class="grid g4">
  {kpi("待发货", "42", "单", "warn", "i-truck")}
  {kpi("今日已发", "168", "单", "ok", "i-box")}
  {kpi("超时未发", "3", "单", "danger", "i-bell")}
  {kpi("平均发货时长", "4.2", "小时", "", "i-chart")}
</div>
<div class="card" style="margin-top:16px"><div class="card-head"><h3>发货单</h3>
  <div class="row"><div class="ipt" style="height:34px;margin:0;width:200px">搜索订单号 / 玩家</div>
    <select class="ipt" style="height:34px;margin:0;width:220px;color:var(--muted)">
      <option>全部状态</option><option>待发货</option><option>已发货</option><option>已签收</option></select>
    <a class="btn sm" href="#">查询</a></div></div>
  <table><thead><tr><th>订单号</th><th>玩家</th><th>内容</th><th class="r">金额</th>
    <th>状态</th><th>下单时间</th><th class="r">操作</th></tr></thead><tbody>{shiprow}</tbody></table>
  <div class="pager">共 42 条 <i>‹</i><b>1</b><i>2</i><i>›</i> 10 条/页</div>
</div>"""))

print("generated:", len(list(OUT.glob("*.html"))), "pages")
for p in sorted(OUT.glob("*.html")):
    print(" -", p.name, p.stat().st_size, "bytes")
