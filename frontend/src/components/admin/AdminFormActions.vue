<script setup lang="ts">
defineEmits<{ (e: 'cancel'): void; (e: 'confirm'): void }>()
defineProps<{ confirmText?: string; cancelText?: string; primary?: boolean }>()
</script>

<template>
  <div class="action-row admin-form-actions">
    <el-button @click="$emit('cancel')">{{ cancelText || '取消' }}</el-button>
    <el-button :type="primary === false ? undefined : 'primary'" @click="$emit('confirm')">{{ confirmText || '保存' }}</el-button>
  </div>
</template>
