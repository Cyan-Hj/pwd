<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { getMe } from '../../api/auth'
import { getMyPhotos, getMyVoices, saveMyPhoto, saveMyVoice, updatePlayerProfile } from '../../api/player'
import { uploadFile } from '../../api/upload'
import { useAuthStore } from '../../store/auth'

const authStore = useAuthStore()

// ── profile form ──────────────────────────────────────────
const profileForm = reactive({
  nickname: '',
  gender: '',
  bio: '',
  serviceRegion: '',
  serviceTags: '',
  availableHours: '',
})
const profileSaving = ref(false)

async function loadProfile() {
  const response = await getMe()
  Object.assign(profileForm, {
    nickname: response.data.nickname || '',
    gender: response.data.gender || '',
    bio: response.data.bio || '',
    serviceRegion: response.data.serviceRegion || '',
    serviceTags: response.data.serviceTags || '',
    availableHours: response.data.availableHours || '',
  })
}

async function submitProfile() {
  profileSaving.value = true
  try {
    await updatePlayerProfile(profileForm)
    await authStore.fetchMe()
    ElMessage.success('资料已保存')
  } finally {
    profileSaving.value = false
  }
}

// ── voice management ──────────────────────────────────────
const voices = ref<any[]>([])
const voiceUploading = ref(false)
const voiceForm = reactive({
  title: '',
  type: '自我介绍',
  url: '',
  duration: 30,
  sortOrder: 1,
})

async function loadVoices() {
  voices.value = (await getMyVoices()).data
}

async function handleVoiceUpload(option: any) {
  voiceUploading.value = true
  try {
    const response = await uploadFile(option.file)
    voiceForm.url = response.data.url
    ElMessage.success('音频上传成功')
  } finally {
    voiceUploading.value = false
  }
}

async function submitVoice() {
  if (!voiceForm.title.trim()) {
    ElMessage.warning('请输入试音标题')
    return
  }
  if (!voiceForm.url.trim()) {
    ElMessage.warning('请先上传音频文件')
    return
  }
  await saveMyVoice(voiceForm)
  ElMessage.success('试音已保存')
  voiceForm.title = ''
  voiceForm.type = '自我介绍'
  voiceForm.duration = 30
  voiceForm.sortOrder = 1
  await loadVoices()
}

// ── photo management ──────────────────────────────────────
const photos = ref<any[]>([])
const photoUploading = ref(false)
const photoForm = reactive({
  url: '',
  category: '形象照',
  sortOrder: 1,
})

async function loadPhotos() {
  photos.value = (await getMyPhotos()).data
}

async function handlePhotoUpload(option: any) {
  photoUploading.value = true
  try {
    const response = await uploadFile(option.file)
    photoForm.url = response.data.url
    ElMessage.success('图片上传成功')
  } finally {
    photoUploading.value = false
  }
}

async function submitPhoto() {
  if (!photoForm.url.trim()) {
    ElMessage.warning('请先上传图片文件')
    return
  }
  await saveMyPhoto(photoForm)
  ElMessage.success('照片已保存')
  photoForm.url = ''
  photoForm.category = '形象照'
  photoForm.sortOrder = 1
  await loadPhotos()
}

// ── lifecycle ─────────────────────────────────────────────
onMounted(async () => {
  await loadProfile()
  await loadVoices()
  await loadPhotos()
})
</script>

<template>
  <div class="page-stack">
    <!-- ════════════════════════════════════════════════
         基本资料
         ════════════════════════════════════════════════ -->
    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Player Setup</p>
          <h2>基本资料</h2>
          <p class="muted">完善昵称、性别、服务区域、标签与可接时间。等级和单价由管理员设置。</p>
        </div>
      </div>

      <div class="stack-form">
        <div class="form-row">
          <label class="field">
            <span>昵称</span>
            <el-input v-model="profileForm.nickname" placeholder="你的陪玩昵称" />
          </label>
          <label class="field">
            <span>性别</span>
            <el-select v-model="profileForm.gender" placeholder="选择性别" clearable>
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
              <el-option label="保密" value="保密" />
            </el-select>
          </label>
        </div>

        <div class="form-row">
          <label class="field">
            <span>服务区域</span>
            <el-input v-model="profileForm.serviceRegion" placeholder="例：全国 / 上海 / 华东" />
          </label>
          <label class="field">
            <span>服务标签</span>
            <el-input v-model="profileForm.serviceTags" placeholder="逗号分隔，例：王者荣耀,和平精英,声控" />
          </label>
        </div>

        <div class="form-row">
          <label class="field">
            <span>可接时间</span>
            <el-input v-model="profileForm.availableHours" placeholder="例：19:00-24:00 / 全天" />
          </label>
          <label class="field" style="opacity:0; pointer-events:none">
            <span>&nbsp;</span>
            <el-input placeholder="占位对齐" />
          </label>
        </div>

        <label class="field">
          <span>个人介绍</span>
          <el-input
            v-model="profileForm.bio"
            type="textarea"
            :rows="5"
            placeholder="个人介绍，例如：擅长位置、可接时间段、服务风格等"
          />
        </label>

        <div class="form-actions">
          <el-button type="primary" :loading="profileSaving" @click="submitProfile">保存资料</el-button>
        </div>
      </div>
    </section>

    <!-- ════════════════════════════════════════════════
         试音管理
         ════════════════════════════════════════════════ -->
    <section class="page-grid page-grid--admin">
      <!-- 左：新增试音 -->
      <section class="panel page-section">
        <div class="section-header">
          <div>
            <p class="eyebrow">Voice Assets</p>
            <h2>添加试音</h2>
          </div>
        </div>

        <div class="stack-form">
          <el-input v-model="voiceForm.title" placeholder="试音标题" />
          <el-select v-model="voiceForm.type" placeholder="试音类型">
            <el-option label="自我介绍" value="自我介绍" />
            <el-option label="风格展示" value="风格展示" />
            <el-option label="互动示例" value="互动示例" />
          </el-select>
          <el-upload :show-file-list="false" :http-request="handleVoiceUpload" accept="audio/*">
            <el-button :loading="voiceUploading">上传音频文件</el-button>
          </el-upload>
          <el-input v-model="voiceForm.url" placeholder="音频 URL（上传后自动填充）" />
          <div class="form-row">
            <label class="field">
              <span>时长（秒）</span>
              <el-input-number v-model="voiceForm.duration" :min="1" :max="600" style="width:100%" />
            </label>
            <label class="field">
              <span>排序</span>
              <el-input-number v-model="voiceForm.sortOrder" :min="1" style="width:100%" />
            </label>
          </div>
          <el-button type="primary" @click="submitVoice">保存试音</el-button>
        </div>
      </section>

      <!-- 右：试音列表 -->
      <section class="panel page-section">
        <div class="section-header">
          <div>
            <p class="eyebrow">Preview List</p>
            <h2>已上传试音</h2>
          </div>
        </div>

        <div class="card-list">
          <article v-for="voice in voices" :key="voice.id" class="info-card info-card--wide">
            <div>
              <strong>{{ voice.title }}</strong>
              <p class="muted">{{ voice.type }} · {{ voice.duration }} 秒</p>
              <p class="muted" style="font-size:12px; word-break:break-all">{{ voice.url }}</p>
            </div>
          </article>
          <p v-if="voices.length === 0" class="muted" style="text-align:center; padding: 32px 0">暂无试音，请上传第一条试音</p>
        </div>
      </section>
    </section>

    <!-- ════════════════════════════════════════════════
         照片管理
         ════════════════════════════════════════════════ -->
    <section class="page-grid page-grid--admin">
      <!-- 左：新增照片 -->
      <section class="panel page-section">
        <div class="section-header">
          <div>
            <p class="eyebrow">Photo Assets</p>
            <h2>添加照片</h2>
          </div>
        </div>

        <div class="stack-form">
          <el-upload :show-file-list="false" :http-request="handlePhotoUpload" accept="image/*">
            <el-button :loading="photoUploading">上传图片文件</el-button>
          </el-upload>
          <el-input v-model="photoForm.url" placeholder="图片 URL（上传后自动填充）" />
          <el-select v-model="photoForm.category" placeholder="照片类型">
            <el-option label="形象照" value="形象照" />
            <el-option label="风格展示" value="风格展示" />
            <el-option label="服务场景" value="服务场景" />
          </el-select>
          <label class="field">
            <span>排序</span>
            <el-input-number v-model="photoForm.sortOrder" :min="1" style="width:100%" />
          </label>
          <el-button type="primary" @click="submitPhoto">保存照片</el-button>
        </div>
      </section>

      <!-- 右：照片墙 -->
      <section class="panel page-section">
        <div class="section-header">
          <div>
            <p class="eyebrow">Gallery</p>
            <h2>已上传照片</h2>
          </div>
        </div>

        <div class="photo-wall">
          <div v-for="photo in photos" :key="photo.id" class="photo-tile">
            <strong>{{ photo.category }}</strong>
            <p class="muted" style="word-break:break-all; font-size:12px">{{ photo.url }}</p>
          </div>
        </div>
        <p v-if="photos.length === 0" class="muted" style="text-align:center; padding: 32px 0">暂无照片，请上传第一张照片</p>
      </section>
    </section>
  </div>
</template>

<style scoped>
.page-stack {
  display: grid;
  gap: 20px;
  max-width: 960px;
  margin: 0 auto;
  animation: pageEnter 500ms cubic-bezier(0.16, 1, 0.3, 1) both;
}
@keyframes pageEnter {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}

/* ── profile form helpers ─────────────────────────────── */
.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.form-actions {
  padding-top: 6px;
}

/* ── responsive ───────────────────────────────────────── */
@media (max-width: 900px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
