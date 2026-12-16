<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { UploadRequestOptions } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  getProfileApi,
  updateNicknameApi,
  uploadAvatarApi,
  type UserProfile,
} from '@/api/user'
import { resolveAvatarUrl } from '@/utils/avatar'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const saving = ref(false)
const profile = ref<UserProfile | null>(null)

const nicknameDialog = ref(false)
const nicknameInput = ref('')

async function fetchProfile() {
  loading.value = true
  try {
    profile.value = await getProfileApi()
    if (profile.value) {
      authStore.userInfo = { ...authStore.userInfo, ...profile.value } as any
    }
  } catch {
    profile.value = null
  } finally {
    loading.value = false
  }
}

onMounted(fetchProfile)

function openNicknameDialog() {
  nicknameInput.value = profile.value?.nickname ?? ''
  nicknameDialog.value = true
}

async function saveNickname() {
  const value = nicknameInput.value.trim()
  if (!value) {
    ElMessage.warning('昵称不能为空')
    return
  }
  if (value.length > 50) {
    ElMessage.warning('昵称不能超过 50 字')
    return
  }
  saving.value = true
  try {
    profile.value = await updateNicknameApi(value)
    if (profile.value) {
      authStore.userInfo = { ...authStore.userInfo, ...profile.value } as any
    }
    nicknameDialog.value = false
    ElMessage.success('昵称修改成功')
  } catch {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

// ===== 自定义头像上传 =====
const AVATAR_ACCEPT = '.jpg,.jpeg,.png,.gif,.webp'
const AVATAR_MAX_SIZE = 2 * 1024 * 1024
const AVATAR_MIME_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

function beforeAvatarUpload(file: File) {
  if (!AVATAR_MIME_TYPES.includes(file.type)) {
    ElMessage.warning('仅支持 JPG / PNG / GIF / WEBP 格式的图片')
    return false
  }
  if (file.size > AVATAR_MAX_SIZE) {
    ElMessage.warning('头像图片不能超过 2MB')
    return false
  }
  return true
}

async function uploadAvatar(options: UploadRequestOptions) {
  saving.value = true
  try {
    const res = await uploadAvatarApi(options.file)
    profile.value = res
    if (res) {
      authStore.userInfo = { ...authStore.userInfo, ...res } as any
    }
    options.onSuccess?.(res)
    ElMessage.success('头像上传成功')
  } catch (error) {
    options.onError?.(error as any)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <AppShell>
    <div class="page-head">
      <h2 class="page-title">个人中心</h2>
      <p class="page-desc">管理你的昵称、头像与收货地址</p>
    </div>

    <div v-loading="loading" class="profile-wrap">
      <div class="card">
        <h3 class="card-title">基本资料</h3>
        <div class="profile-body">
          <el-avatar :size="72" :src="resolveAvatarUrl(profile?.avatar)">
            {{ (profile?.nickname || profile?.username || 'U').slice(0, 1) }}
          </el-avatar>

          <div class="profile-info">
            <div class="info-line">
              <span class="info-label">昵称</span>
              <span class="info-value">{{ profile?.nickname || '未设置' }}</span>
              <el-button link type="primary" @click="openNicknameDialog">修改</el-button>
            </div>
            <div class="info-line">
              <span class="info-label">账号</span>
              <span class="info-value">{{ profile?.username }}</span>
            </div>
            <div class="info-line">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ profile?.phone || '未绑定' }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="card">
        <h3 class="card-title">更换头像</h3>
        <p class="card-hint">支持 JPG / PNG / GIF / WEBP 格式，大小不超过 2MB</p>
        <div class="avatar-picker">
          <el-avatar :size="64" :src="resolveAvatarUrl(profile?.avatar)">
            {{ (profile?.nickname || profile?.username || 'U').slice(0, 1) }}
          </el-avatar>

          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :accept="AVATAR_ACCEPT"
            :disabled="saving"
            :before-upload="beforeAvatarUpload"
            :http-request="uploadAvatar"
          >
            <div class="upload-tile">
              <span class="upload-plus">+</span>
              <span class="upload-text">上传头像</span>
            </div>
          </el-upload>
        </div>
      </div>

      <div class="card entry-card" @click="router.push('/user/address')">
        <div>
          <h3 class="card-title">收货地址管理</h3>
          <p class="card-hint">新增、修改、删除收货地址，可设置默认地址</p>
        </div>
        <span class="entry-arrow">›</span>
      </div>
    </div>

    <el-dialog v-model="nicknameDialog" title="修改昵称" width="380px">
      <el-input v-model="nicknameInput" maxlength="50" show-word-limit placeholder="请输入新昵称" />
      <template #footer>
        <el-button @click="nicknameDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveNickname">保存</el-button>
      </template>
    </el-dialog>
  </AppShell>
</template>

<style scoped>
.page-head {
  margin-bottom: 18px;
}

.page-title {
  margin: 0 0 6px;
  font-size: 20px;
  color: #303133;
}

.page-desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.profile-wrap {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}

.card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 18px 20px;
}

.card-title {
  margin: 0 0 8px;
  font-size: 15px;
  color: #303133;
}

.card-hint {
  margin: 0 0 12px;
  font-size: 13px;
  color: #909399;
}

.profile-body {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-top: 12px;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex: 1;
}

.info-line {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.info-label {
  width: 64px;
  color: #909399;
}

.info-value {
  color: #303133;
  flex: 1;
}

.avatar-picker {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-uploader {
  display: inline-block;
}

.upload-tile {
  box-sizing: border-box;
  width: 64px;
  height: 64px;
  border: 2px dashed #dcdfe6;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.upload-tile:hover {
  border-color: #ff7a45;
  color: #ff7a45;
}

.upload-plus {
  font-size: 20px;
  line-height: 1;
}

.upload-text {
  font-size: 11px;
  line-height: 1;
}

.entry-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  transition: border-color 0.2s;
}

.entry-card:hover {
  border-color: #ffb08a;
}

.entry-card .card-title {
  margin-bottom: 4px;
}

.entry-card .card-hint {
  margin: 0;
}

.entry-arrow {
  font-size: 24px;
  color: #c0c4cc;
}
</style>
