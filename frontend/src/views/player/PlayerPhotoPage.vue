<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { getMyPhotos, saveMyPhoto } from '../../api/player'
import { uploadFile } from '../../api/upload'

const photos = ref<any[]>([])
const uploading = ref(false)
const form = reactive({
  url: '',
  category: '形象照',
  sortOrder: 1,
})

async function loadPhotos() {
  photos.value = (await getMyPhotos()).data
}

async function handleUpload(option: any) {
  uploading.value = true
  try {
    const response = await uploadFile(option.file)
    form.url = response.data.url
    ElMessage.success('图片上传成功')
  } finally {
    uploading.value = false
  }
}

async function submit() {
  await saveMyPhoto(form)
  ElMessage.success('照片已保存')
  form.url = ''
  await loadPhotos()
}

onMounted(loadPhotos)
</script>

<template>
  <section class="page-grid page-grid--admin">
    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Photo Assets</p>
          <h2>照片管理</h2>
        </div>
      </div>

      <div class="stack-form">
        <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
          <el-button :loading="uploading">上传图片文件</el-button>
        </el-upload>
        <el-input v-model="form.url" placeholder="图片 URL" />
        <el-select v-model="form.category" placeholder="照片类型">
          <el-option label="形象照" value="形象照" />
          <el-option label="风格展示" value="风格展示" />
          <el-option label="服务场景" value="服务场景" />
        </el-select>
        <el-input-number v-model="form.sortOrder" :min="1" />
        <el-button type="primary" @click="submit">保存照片</el-button>
      </div>
    </section>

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
          <p class="muted">{{ photo.url }}</p>
        </div>
      </div>
    </section>
  </section>
</template>
