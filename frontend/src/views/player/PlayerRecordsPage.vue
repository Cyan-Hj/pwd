<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getMyServiceRecords } from '../../api/player'

const records = ref<any[]>([])

onMounted(async () => {
  records.value = (await getMyServiceRecords()).data
})
</script>

<template>
  <section class="panel page-section">
    <div class="section-header">
      <div>
        <p class="eyebrow">My Reports</p>
        <h2>我的报单</h2>
      </div>
    </div>

    <div class="card-list">
      <article v-for="record in records" :key="record.id" class="info-card info-card--wide">
        <div>
          <strong>{{ record.orderNo }}</strong>
          <p class="muted">{{ record.serviceType }} · {{ record.serviceHours }} 小时</p>
          <p class="muted">状态：{{ record.status }} <span v-if="record.rejectReason">· {{ record.rejectReason }}</span></p>
        </div>
        <strong>¥{{ record.totalAmount }}</strong>
      </article>
    </div>
  </section>
</template>
