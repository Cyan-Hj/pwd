<script setup lang="ts">
defineProps<{ items: Array<{ eyebrow: string; value: string | number }> }>()
</script>

<template>
  <div class="kpi-bar">
    <article v-for="item in items" :key="item.eyebrow" class="stat-card">
      <p class="eyebrow">{{ item.eyebrow }}</p>
      <h2 class="num">{{ item.value }}</h2>
    </article>
  </div>
</template>
