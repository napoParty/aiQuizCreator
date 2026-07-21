<script setup lang="ts">
import type { ValidationError } from '../types/quiz'

defineProps<{
  hasQuizzes: boolean
  isConfirmed: boolean
  errors: ValidationError[]
}>()

const emit = defineEmits<{
  confirm: []
}>()
</script>

<template>
  <section class="confirm-panel" aria-label="問題の確定">
    <div v-if="isConfirmed" class="confirmed-message">
      <span aria-hidden="true">✓</span>
      全問題が確定されました。（サーバーログに出力済み）
    </div>

    <template v-else>
      <div v-if="errors.length > 0" class="validation-errors" role="alert">
        <h3>バリデーションエラー</h3>
        <ul>
          <li v-for="error in errors" :key="error.id">
            <strong>問題 {{ error.id.substring(0, 8) }}...</strong>:
            {{ error.reasons.join(', ') }}
          </li>
        </ul>
      </div>

      <button
        class="btn-confirm"
        :disabled="!hasQuizzes"
        @click="emit('confirm')"
      >
        全問題を確定する
      </button>

      <p v-if="!hasQuizzes" class="hint">問題が1件以上ある場合に確定できます。</p>
    </template>
  </section>
</template>

<style scoped>
.confirm-panel {
  background: #f5f5f5;
  padding: 1.5rem;
  border-radius: 8px;
  margin-top: 1.5rem;
}

.confirmed-message {
  color: #2e7d32;
  font-weight: 600;
  font-size: 1.1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.validation-errors {
  background: #ffebee;
  padding: 1rem;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.validation-errors h3 {
  margin: 0 0 0.5rem;
  color: #c62828;
  font-size: 1rem;
}

.validation-errors ul {
  margin: 0;
  padding-left: 1.2rem;
}

.validation-errors li {
  margin-bottom: 0.3rem;
  font-size: 0.9rem;
  color: #c62828;
}

.btn-confirm {
  background: #2e7d32;
  color: white;
  border: none;
  padding: 0.7rem 2rem;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.btn-confirm:hover:not(:disabled) {
  background: #1b5e20;
}

.btn-confirm:disabled {
  background: #bdbdbd;
  cursor: not-allowed;
}

.hint {
  margin: 0.5rem 0 0;
  font-size: 0.85rem;
  color: #757575;
}
</style>
