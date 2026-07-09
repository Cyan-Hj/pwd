<script setup lang="ts">
defineProps<{ visible: boolean; title: string; size?: string }>()
defineEmits<{ (e: 'update:visible', v: boolean): void }>()
</script>

<template>
  <el-drawer :model-value="visible" @update:model-value="$emit('update:visible', $event)" :title="title" :size="size || '440px'">
    <div class="stack-form admin-drawer-shell">
      <slot />
    </div>
  </el-drawer>
</template>

<style scoped>
.admin-drawer-shell { gap: 12px; }
</style>
