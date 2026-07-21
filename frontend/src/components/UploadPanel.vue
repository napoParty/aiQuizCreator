<script setup lang="ts">
import { useUpload } from '../composables/useUpload'

const emit = defineEmits<{
  generate: [file: File, count: number]
}>()

const {
  fileName,
  fileError,
  questionCount,
  countError,
  canGenerate,
  selectFile,
  validateCount
} = useUpload()

function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0] ?? null
  selectFile(file)
}

function onCountInput(event: Event) {
  const input = event.target as HTMLInputElement
  validateCount(input.value)
}

function onGenerate() {
  const input = document.querySelector<HTMLInputElement>('input[type="file"]')
  const file = input?.files?.[0]
  if (file && questionCount.value) {
    emit('generate', file, questionCount.value)
  }
}
</script>

<template>
  <section class="upload-panel" aria-label="PDFアップロード">
    <h2>教材PDFのアップロード</h2>

    <div class="form-group">
      <label for="pdf-file">PDFファイル</label>
      <input
        id="pdf-file"
        type="file"
        accept=".pdf"
        @change="onFileChange"
      />
      <p v-if="fileName" class="file-info">選択中: {{ fileName }}</p>
      <p v-if="fileError" class="error" role="alert">{{ fileError }}</p>
    </div>

    <div class="form-group">
      <label for="question-count">生成する問題数 (1〜30)</label>
      <input
        id="question-count"
        type="number"
        min="1"
        max="30"
        placeholder="例: 10"
        @input="onCountInput"
      />
      <p v-if="countError" class="error" role="alert">{{ countError }}</p>
    </div>

    <button
      class="btn-primary"
      :disabled="!canGenerate"
      @click="onGenerate"
    >
      問題を生成する
    </button>
  </section>
</template>

<style scoped>
.upload-panel {
  background: #f5f5f5;
  padding: 1.5rem;
  border-radius: 8px;
  margin-bottom: 1.5rem;
}

.upload-panel h2 {
  margin: 0 0 1rem;
  font-size: 1.2rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  font-weight: 600;
  margin-bottom: 0.3rem;
}

.form-group input[type="file"],
.form-group input[type="number"] {
  width: 100%;
  max-width: 400px;
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 1rem;
}

.file-info {
  margin: 0.3rem 0 0;
  color: #2e7d32;
  font-size: 0.9rem;
}

.error {
  margin: 0.3rem 0 0;
  color: #c62828;
  font-size: 0.9rem;
}

.btn-primary {
  background: #1565c0;
  color: white;
  border: none;
  padding: 0.7rem 1.5rem;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-primary:hover:not(:disabled) {
  background: #0d47a1;
}

.btn-primary:disabled {
  background: #bdbdbd;
  cursor: not-allowed;
}
</style>
