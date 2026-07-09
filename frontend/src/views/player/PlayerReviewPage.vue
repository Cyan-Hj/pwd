<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getMyReviews } from '../../api/player'

const reviews = ref<any[]>([])

onMounted(async () => {
  reviews.value = (await getMyReviews()).data
})
</script>

<template>
  <section class="panel page-section">
    <div class="section-header">
      <div>
        <p class="eyebrow">Review Feedback</p>
        <h2>我的评价</h2>
      </div>
    </div>

    <div class="card-list">
      <article v-for="review in reviews" :key="review.id" class="info-card info-card--wide">
        <div>
          <strong>{{ review.rating }} 星</strong>
          <p class="muted">{{ review.content || '客户未填写文字评价。' }}</p>
          <p class="muted">{{ review.tags }}</p>
        </div>
      </article>
    </div>
  </section>
</template>
