<template>
  <div class="login">
    <!-- 左侧品牌区：背景图由本项目生成（frontend/src/assets/login-bg.jpg），非外链 -->
    <div class="left" :style="{ backgroundImage: `url(${bg})` }">
      <div class="row" style="gap: 10px">
        <span class="mk-logo">盲</span>
        <b style="letter-spacing: 0.1em">盲盒星球 BLINDBOX</b>
      </div>

      <div>
        <div class="row" style="gap: 8px; margin-bottom: 16px">
          <span class="tag" style="background: rgba(255, 255, 255, 0.16); color: #fff">概率公示</span>
          <span class="tag legend" style="background: rgba(255, 94, 156, 0.28); color: #FFC2D8">库存实时对账</span>
        </div>
        <h1>每一次开盒<br />都算得清</h1>
        <p>
          概率公开可查、库存实时对账、稀有款不虚标。潮玩盲盒抽盒与库存盲池管理系统，
          给玩家和商家同一份账本。
        </p>
        <div class="row" style="margin-top: 26px; gap: 28px">
          <div>
            <div class="hero-num" style="color: #FFB020">1000‰</div>
            <div class="tiny" style="color: rgba(255, 255, 255, 0.62)">概率总和校验</div>
          </div>
          <div>
            <div class="hero-num" style="color: #FF9EC0">12</div>
            <div class="tiny" style="color: rgba(255, 255, 255, 0.62)">端盒不重复</div>
          </div>
          <div>
            <div class="hero-num" style="color: #8AF0D0">7×24</div>
            <div class="tiny" style="color: rgba(255, 255, 255, 0.62)">库存联动</div>
          </div>
        </div>
      </div>

      <div class="tiny" style="color: rgba(255, 255, 255, 0.5)">
        © 2026 盲盒星球 · 毕业设计演示系统 · 账号仅用于教学演示
      </div>
    </div>

    <!-- 右侧表单区 -->
    <div class="right">
      <div class="form">
        <h2>{{ isRegister ? '创建玩家账号' : '欢迎回来' }}</h2>
        <div class="sub">
          {{ isRegister ? '注册后即为玩家身份，可抽盒、兑换、集卡' : '登录后进入对应的玩家 / 运营 / 仓库工作台' }}
        </div>

        <el-form :model="form" @submit.prevent>
          <el-form-item>
            <el-input v-model="form.username" placeholder="请输入账号" size="large" :prefix-icon="User" />
          </el-form-item>
          <el-form-item v-if="isRegister">
            <el-input v-model="form.realName" placeholder="请输入昵称" size="large" :prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              @keyup.enter="submit"
            />
          </el-form-item>
        </el-form>

        <div class="between" style="margin: 2px 0 16px">
          <el-checkbox v-model="remember" size="small">记住账号</el-checkbox>
          <span class="tiny muted">{{ isRegister ? '密码至少 6 位' : '忘记密码请联系管理员重置' }}</span>
        </div>

        <el-button class="submit" type="primary" :loading="loading" @click="submit">
          {{ isRegister ? '注 册' : '登 录' }}
        </el-button>

        <div class="switch-line">
          <el-button link type="primary" @click="toggle">
            {{ isRegister ? '已有账号，返回登录' : '没有账号？注册玩家账号' }}
          </el-button>
        </div>

        <div v-if="!isRegister" class="demo">
          <div @click="fill('player01')"><b>player01 / 123456</b>玩家 · 苏晚</div>
          <div @click="fill('operator01')"><b>operator01 / 123456</b>运营 · 林知夏</div>
          <div @click="fill('wh01')"><b>wh01 / 123456</b>仓库 · 陈海</div>
          <div @click="fill('admin')"><b>admin / admin123</b>平台管理员</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard } from '@element-plus/icons-vue'
import { doLogin, homePath } from '@/store/user'
import { register as apiRegister } from '@/api'
import bg from '@/assets/login-bg.jpg'

const router = useRouter()
const loading = ref(false)
const isRegister = ref(false)
const remember = ref(true)
const form = reactive({ username: '', password: '', realName: '' })

onMounted(() => {
  // 记住上次登录的账号，密码不落盘
  const last = localStorage.getItem('lastUsername')
  if (last) form.username = last
})

function fill(username) {
  form.username = username
  form.password = username === 'admin' ? 'admin123' : '123456'
}

function toggle() {
  isRegister.value = !isRegister.value
  form.password = ''
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号与密码')
    return
  }
  loading.value = true
  try {
    let data
    if (isRegister.value) {
      data = await apiRegister({ ...form })
      ElMessage.success('注册成功，正在进入抽盒大厅')
    } else {
      data = await doLogin(form.username.trim(), form.password)
      if (remember.value) localStorage.setItem('lastUsername', form.username.trim())
      ElMessage.success('欢迎回来，' + (data.userInfo.realName || data.userInfo.username))
    }
    // 直接按会话写回，避免注册后再次请求
    if (isRegister.value) {
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
      window.location.href = homePath(data.userInfo.roleCode)
      return
    }
    router.push(homePath(data.userInfo.roleCode))
  } catch (e) {
    /* request.js 已提示 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.mk-logo {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: rgba(255, 94, 156, 0.26);
  color: #FFC2D8;
}
.hero-num {
  font-size: 26px;
  font-weight: 700;
  font-family: 'JetBrains Mono', ui-monospace, Consolas, monospace;
}
.switch-line {
  margin-top: 10px;
  text-align: center;
}
:deep(.el-form-item) { margin-bottom: 14px; }
</style>
