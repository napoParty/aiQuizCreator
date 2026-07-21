<script setup lang="ts">
defineProps<{
  disabled: boolean
}>()

const emit = defineEmits<{
  add: []
}>()
</script>

<template>
  <button
    class="btn-manual-add"
    :disabled="disabled"
    @click="emit('add')"
  >
    + 手動で追加
  </button>
</template>

<style scoped>
.btn-manual-add {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  background: white;
  color: #1565c0;
  border: 2px dashed #1565c0;
  padding: 0.6rem 1.2rem;
  border-radius: 6px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 1rem;
}

.btn-manual-add:hover:not(:disabled) {
  background: #e3f2fd;
}

.btn-manual-add:disabled {
  color: #bdbdbd;
  border-color: #bdbdbd;
  cursor: not-allowed;
}
</style>
