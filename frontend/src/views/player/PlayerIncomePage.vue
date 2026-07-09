<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getMyIncomeRecords } from '../../api/player'

const records = ref<any[]>([])

onMounted(async () => {
  records.value = (await getMyIncomeRecords()).data
})
</script>

<template>
  <section class="panel page-section">
    <div class="section-header">
      <div>
        <p class="eyebrow">Income Ledger</p>
        <h2>我的收入</h2>
      </div>
    </div>

    <div class="card-list">
      <article v-for="record in records" :key="record.id" class="info-card info-card--wide">
        <div>
          <strong>{{ record.description }}</strong>
          <p class="muted">{{ record.type }} · {{ record.createdAt }}</p>
        </div>
        <strong>¥{{ record.amount }}</strong>
      </article>
    </div>
  </section>
</template>
