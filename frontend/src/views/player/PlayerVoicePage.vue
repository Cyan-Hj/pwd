<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { getMyVoices, saveMyVoice } from '../../api/player'
import { uploadFile } from '../../api/upload'

const voices = ref<any[]>([])
const uploading = ref(false)
const form = reactive({
  title: '',
  type: '自我介绍',
  url: '',
  duration: 30,
  sortOrder: 1,
})

async function loadVoices() {
  voices.value = (await getMyVoices()).data
}

async function handleUpload(option: any) {
  uploading.value = true
  try {
    const response = await uploadFile(option.file)
    form.url = response.data.url
    ElMessage.success('音频上传成功')
  } finally {
    uploading.value = false
  }
}

async function submit() {
  await saveMyVoice(form)
  ElMessage.success('试音已保存')
  form.title = ''
  form.url = ''
  await loadVoices()
}

onMounted(loadVoices)
</script>

<template>
  <section class="page-grid page-grid--admin">
    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Voice Assets</p>
          <h2>试音管理</h2>
        </div>
      </div>

      <div class="stack-form">
        <el-input v-model="form.title" placeholder="试音标题" />
        <el-select v-model="form.type" placeholder="试音类型">
          <el-option label="自我介绍" value="自我介绍" />
          <el-option label="风格展示" value="风格展示" />
          <el-option label="互动示例" value="互动示例" />
        </el-select>
        <el-upload :show-file-list="false" :http-request="handleUpload" accept="audio/*">
          <el-button :loading="uploading">上传音频文件</el-button>
        </el-upload>
        <el-input v-model="form.url" placeholder="音频 URL" />
        <el-input-number v-model="form.duration" :min="1" :max="60" />
        <el-input-number v-model="form.sortOrder" :min="1" />
        <el-button type="primary" @click="submit">保存试音</el-button>
      </div>
    </section>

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
            <p class="muted">{{ voice.url }}</p>
          </div>
        </article>
      </div>
    </section>
  </section>
</template>
