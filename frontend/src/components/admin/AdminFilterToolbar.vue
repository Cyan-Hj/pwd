<script setup lang="ts">
</script>

<template>
  <div class="admin-filter-toolbar">
    <div class="admin-filter-toolbar__main">
      <slot />
    </div>
    <div v-if="$slots.meta" class="admin-filter-toolbar__meta">
      <slot name="meta" />
    </div>
  </div>
</template>

<style scoped>
.admin-filter-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  flex-wrap: wrap;
}
.admin-filter-toolbar__main {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.admin-filter-toolbar__meta {
  display: flex;
  gap: 8px;
  align-items: center;
}
</style>
