<script setup lang="ts">
import type { GenerationStage } from '../composables/useGeneration'

defineProps<{
  stage: GenerationStage
  errorMessage: string
}>()

const emit = defineEmits<{
  retry: []
}>()
</script>

<template>
  <section v-if="stage !== 'idle'" class="generation-progress" aria-live="polite" aria-label="生成進捗">
    <div v-if="stage === 'analyzing'" class="progress-item active">
      <span class="spinner" aria-hidden="true"></span>
      <span>第1段階: 文書を分析中...</span>
    </div>

    <div v-if="stage === 'generating'" class="progress-item active">
      <span class="spinner" aria-hidden="true"></span>
      <span>第2段階: 問題を生成中...</span>
    </div>

    <div v-if="stage === 'complete'" class="progress-item complete">
      <span aria-hidden="true">✓</span>
      <span>生成完了</span>
    </div>

    <div v-if="stage === 'error'" class="progress-item error">
      <span aria-hidden="true">✗</span>
      <span>{{ errorMessage }}</span>
      <button class="btn-retry" @click="emit('retry')">再試行</button>
    </div>
  </section>
</template>

<style scoped>
.generation-progress {
  background: #e3f2fd;
  padding: 1rem 1.5rem;
  border-radius: 8px;
  margin-bottom: 1.5rem;
}

.progress-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1rem;
}

.progress-item.active {
  color: #1565c0;
}

.progress-item.complete {
  color: #2e7d32;
}

.progress-item.error {
  color: #c62828;
}

.spinner {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid currentColor;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.btn-retry {
  margin-left: 1rem;
  background: #c62828;
  color: white;
  border: none;
  padding: 0.3rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
}

.btn-retry:hover {
  background: #b71c1c;
}
</style>
