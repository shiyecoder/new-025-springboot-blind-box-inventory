<template>
  <div class="uploader">
    <el-upload
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="doUpload"
      accept="image/*"
    >
      <div class="box" :class="{ round }">
        <img v-if="modelValue" :src="modelValue" alt="上传预览" />
        <div v-else class="ph">
          <el-icon><Plus /></el-icon>
          <span class="tiny">{{ tip }}</span>
        </div>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { uploadFile } from '@/api'

/**
 * 通用图片上传：走 /api/file/upload，回填相对路径（/uploads/xxx）
 * 业务表只存 URL，禁止在页面里硬编码外链（需求文档硬性要求 1、16）
 */
const props = defineProps({
  modelValue: { type: String, default: '' },
  bizType: { type: String, default: 'common' },
  tip: { type: String, default: '上传图片' },
  round: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

function beforeUpload(file) {
  const ok = /image\/(png|jpe?g|webp|gif)/.test(file.type)
  if (!ok) {
    ElMessage.error('只支持 jpg / png / webp / gif 图片')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片不能超过 5MB')
    return false
  }
  return true
}

async function doUpload({ file }) {
  try {
    const data = await uploadFile(file, props.bizType)
    emit('update:modelValue', data.url)
    ElMessage.success('上传成功')
  } catch (e) {
    /* request.js 已提示 */
  }
}
</script>

<style scoped>
.box {
  width: 96px;
  height: 72px;
  border-radius: 10px;
  border: 1px dashed var(--line);
  background: #FBFAFF;
  display: grid;
  place-items: center;
  overflow: hidden;
  cursor: pointer;
}
.box.round { width: 84px; height: 84px; border-radius: 50%; }
.box img { width: 100%; height: 100%; object-fit: cover; }
.ph { display: grid; place-items: center; gap: 2px; color: var(--muted); font-size: 18px; }
.box:hover { border-color: var(--primary); }
</style>
