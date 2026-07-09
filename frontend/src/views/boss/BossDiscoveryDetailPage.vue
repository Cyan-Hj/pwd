<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getPlatformConfig } from '../../api/boss'
import { getPlayerProfile } from '../../api/player'

const route = useRoute()
const profile = ref<any | null>(null)
const supportWechat = ref('')
const supportPhone = ref('')

onMounted(async () => {
  const id = Number(route.params.id)
  profile.value = (await getPlayerProfile(id)).data
  supportWechat.value = (await getPlatformConfig('platform.support_wechat')).data.value
  supportPhone.value = (await getPlatformConfig('platform.support_phone')).data.value
})
</script>

<template>
  <section v-if="profile" class="page-grid">
    <div class="panel page-section profile-hero">
      <div class="profile-hero__header">
        <div class="profile-hero__avatar">{{ (profile.nickname || '?').slice(0, 1) }}</div>
        <div>
          <p class="eyebrow">Playmate Profile</p>
          <h2>{{ profile.nickname }}</h2>
          <p class="muted">{{ profile.levelName || '未分级' }} · {{ profile.serviceRegion || '服务区域待完善' }}</p>
        </div>
        <div class="profile-hero__price">¥{{ profile.pricePerHour || 0 }}/小时</div>
      </div>

      <p class="profile-hero__bio">{{ profile.bio || '这个服务者还没有填写简介。' }}</p>

      <div class="boss-card__tags">
        <span v-for="tag in profile.serviceTags" :key="tag" class="tag-chip">{{ tag }}</span>
      </div>
    </div>

    <div class="profile-grid">
      <section class="panel page-section">
        <p class="eyebrow">Voice</p>
        <h3>试音展示</h3>
        <div class="stack-form">
          <div v-for="voice in profile.voices" :key="voice.id" class="voice-card">
            <div class="voice-card__info">
              <strong>{{ voice.title }}</strong>
              <p class="muted">{{ voice.type }} · {{ (voice.duration || 30) }} 秒</p>
            </div>
            <audio :src="voice.url" controls preload="none" class="voice-player"></audio>
          </div>
          <p v-if="!profile.voices.length" class="muted">暂未上传试音。</p>
        </div>
      </section>

      <section class="panel page-section">
        <p class="eyebrow">Photos</p>
        <h3>照片墙</h3>
        <div class="photo-wall">
          <div v-for="photo in profile.photos" :key="photo.id" class="photo-tile">
            <img :src="photo.url" :alt="photo.category" class="photo-tile__img" />
            <p class="photo-tile__label">{{ photo.category }}</p>
          </div>
          <p v-if="!profile.photos.length" class="muted">暂未上传照片。</p>
        </div>
      </section>

      <section class="panel page-section">
        <p class="eyebrow">Reviews</p>
        <h3>客户评价</h3>
        <div class="stack-form">
          <div v-for="review in profile.reviews" :key="review.id" class="info-card info-card--wide">
            <div>
              <strong>{{ review.rating }} 星</strong>
              <p class="muted">{{ review.content || '该评价未填写文字内容。' }}</p>
              <p class="muted">{{ review.tags }}</p>
            </div>
          </div>
          <p v-if="!profile.reviews.length" class="muted">暂时还没有公开评价。</p>
        </div>
      </section>

      <section class="panel page-section">
        <p class="eyebrow">Contact</p>
        <h3>联系客服安排服务</h3>
        <div class="stack-form">
          <div class="info-card info-card--wide">
            <div>
              <strong>客服微信</strong>
              <p class="muted">{{ supportWechat }}</p>
            </div>
          </div>
          <div class="info-card info-card--wide">
            <div>
              <strong>客服电话</strong>
              <p class="muted">{{ supportPhone }}</p>
            </div>
          </div>
        </div>
      </section>
    </div>
  </section>
</template>

<style scoped>
.voice-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 16px;
  background: var(--el-bg-color, #f5f7fa);
  border-radius: 8px;
}
.voice-card__info {
  flex: 1;
  min-width: 0;
}
.voice-player {
  height: 40px;
  flex-shrink: 0;
}

.photo-tile {
  overflow: hidden;
  border-radius: 8px;
}
.photo-tile__img {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: contain;
  border-radius: 6px;
  background: var(--el-bg-color, #f0f2f5);
}
.photo-tile__label {
  margin-top: 6px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  text-align: center;
}
</style>
