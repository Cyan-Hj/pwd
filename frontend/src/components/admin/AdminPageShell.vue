<script setup lang="ts">
defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  eyebrow: { type: String, default: '' },
  index: { type: String, default: '' },
})
</script>

<template>
  <section class="admin-page-shell">
    <header class="admin-page-shell__header">
      <div>
        <p v-if="eyebrow" class="eyebrow">
          <span>{{ eyebrow }}</span>
          <em v-if="index">/ {{ index }}</em>
        </p>
        <h2>{{ title }}</h2>
        <p v-if="subtitle" class="muted">{{ subtitle }}</p>
      </div>
      <div class="admin-page-shell__actions">
        <slot name="actions" />
      </div>
    </header>

    <div v-if="$slots.kpi" class="admin-page-shell__kpi">
      <slot name="kpi" />
    </div>

    <div class="admin-page-shell__filters">
      <slot name="filters" />
    </div>

    <div class="admin-page-shell__content">
      <slot />
    </div>
  </section>
</template>

<style scoped>
.admin-page-shell__actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
.admin-page-shell__actions:empty { display: none; }

.admin-page-shell__kpi { position: relative; z-index: 1; }
.admin-page-shell__kpi:empty { display: none; }

.eyebrow em {
  font-style: normal;
  color: rgba(20, 24, 40, 0.35);
  letter-spacing: 0.16em;
  margin-left: 4px;
}
</style>
