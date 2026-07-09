<script setup lang="ts">
const props = defineProps<{
  label: string
  type?: 'success' | 'warning' | 'danger' | 'primary' | 'info' | ''
  size?: 'small' | 'default' | 'large'
  plain?: boolean
}>()
</script>

<template>
  <el-tag :type="props.type || 'info'" :size="props.size || 'small'" :effect="props.plain ? 'plain' : 'light'">
    {{ props.label }}
  </el-tag>
</template>
