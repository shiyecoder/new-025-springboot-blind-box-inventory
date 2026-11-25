<template>
  <div class="acct-page">
    <div class="acct-top">
      <div class="row" style="gap: 14px">
        <div class="mk">盲</div>
        <div>
          <div style="font-size: 15px; font-weight: 700; letter-spacing: 0.06em">盲盒星球 · 个人中心</div>
          <div class="tiny" style="color: rgba(255, 255, 255, 0.62)">账号资料与安全设置</div>
        </div>
      </div>
      <el-button link style="color: rgba(255, 255, 255, 0.86)" @click="goHome">返回工作台 →</el-button>
    </div>

    <div class="wrap" style="padding-top: 24px">
      <div class="grid g2" style="align-items: start">
        <!-- 资料卡 -->
        <div class="card" style="margin-top: 0">
          <div class="card-head"><h3>账号资料</h3></div>
          <div class="card-body">
            <div class="row" style="gap: 16px; margin-bottom: 18px">
              <ImgUploader v-model="form.avatar" biz-type="avatar" round tip="头像" />
              <div>
                <div style="font-size: 16px; font-weight: 600">{{ form.realName || form.username }}</div>
                <div class="tiny muted" style="margin-top: 3px">
                  {{ profile.roleName || ROLE_NAME[profile.roleCode] || '—' }} ·
                  <span class="mono">@{{ profile.username }}</span>
                </div>
                <span class="tag" style="margin-top: 8px">
                  <span class="dot" />{{ profile.status === 0 ? '已停用' : '正常' }}
                </span>
              </div>
            </div>

            <el-form label-width="90px">
              <el-form-item label="登录账号">
                <el-input :model-value="profile.username" disabled />
              </el-form-item>
              <el-form-item label="姓名">
                <el-input v-model="form.realName" maxlength="20" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" maxlength="11" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="最近登录">
                <span class="mono tiny muted">{{ formatTime(profile.lastLoginAt) }}</span>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- 安全设置 -->
        <div class="card" style="margin-top: 0">
          <div class="card-head"><h3>安全设置</h3></div>
          <div class="card-body">
            <el-form label-width="90px">
              <el-form-item label="原密码">
                <el-input v-model="pwd.oldPassword" type="password" show-password placeholder="请输入原密码" />
              </el-form-item>
              <el-form-item label="新密码">
                <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input v-model="pwd.confirm" type="password" show-password placeholder="再次输入新密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="pwdSaving" @click="savePwd">修改密码</el-button>
              </el-form-item>
            </el-form>

            <div class="tips">
              <div class="tips-t">安全提示</div>
              <p>密码使用 BCrypt 加密存储，系统不保存明文；修改成功后当前登录状态仍然有效，下次登录请使用新密码。</p>
            </div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3 class="t13">我的权限点</h3></div>
        <div class="card-body" style="padding: 12px 18px 16px">
          <div class="perm-wrap">
            <span v-for="p in permissions" :key="p" class="tag mono" style="font-size: 11.5px">{{ p }}</span>
            <span v-if="!permissions.length" class="tiny muted">当前角色没有单独配置的权限点</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImgUploader from '@/components/ImgUploader.vue'
import { changePassword, updateProfile } from '@/api'
import { ROLE_NAME, homePath, refreshProfile, state } from '@/store/user'
import { formatTime } from '@/utils/format'

const router = useRouter()
const profile = ref({})
const permissions = ref([])
const saving = ref(false)
const pwdSaving = ref(false)
const form = reactive({ realName: '', phone: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })

function goHome() {
  router.push(homePath(state.userInfo && state.userInfo.roleCode))
}

async function save() {
  saving.value = true
  try {
    await updateProfile({ realName: form.realName, phone: form.phone, avatar: form.avatar })
    const info = await refreshProfile()
    profile.value = info
    permissions.value = info.permissions || []
    ElMessage.success('资料已保存')
  } finally {
    saving.value = false
  }
}

async function savePwd() {
  if (!pwd.oldPassword || !pwd.newPassword) {
    ElMessage.warning('请填写原密码与新密码')
    return
  }
  if (pwd.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.newPassword !== pwd.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdSaving.value = true
  try {
    await changePassword({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    ElMessage.success('密码已修改')
    pwd.oldPassword = ''
    pwd.newPassword = ''
    pwd.confirm = ''
  } finally {
    pwdSaving.value = false
  }
}

onMounted(async () => {
  const info = await refreshProfile()
  profile.value = info
  permissions.value = info.permissions || []
  form.realName = info.realName || ''
  form.phone = info.phone || ''
  form.avatar = info.avatar || ''
})
</script>

<style scoped>
.acct-page {
  min-height: 100vh;
  background: var(--bg);
}
.acct-top {
  height: 66px;
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  background: linear-gradient(90deg, #1b1036, #3b1d6b 60%, #54268f);
}
.acct-top .mk {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  display: grid;
  place-items: center;
  background: rgba(255, 94, 156, 0.24);
  color: #ff9ec0;
  font-size: 13px;
}
.tips {
  margin-top: 8px;
  border-radius: 12px;
  background: #faf8ff;
  border: 1px dashed #ddd0ff;
  padding: 12px 14px;
}
.tips-t {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary);
}
.tips p {
  margin: 6px 0 0;
  font-size: 12.5px;
  line-height: 21px;
  color: var(--muted);
}
.perm-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
