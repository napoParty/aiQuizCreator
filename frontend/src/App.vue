<script setup lang="ts">
import { computed } from 'vue'
import type { Quiz } from './types/quiz'
import { useQuizApi } from './composables/useQuizApi'
import { useGeneration } from './composables/useGeneration'
import { useQuizList } from './composables/useQuizList'
import AppHeader from './components/AppHeader.vue'
import UploadPanel from './components/UploadPanel.vue'
import GenerationProgress from './components/GenerationProgress.vue'
import QuizList from './components/QuizList.vue'
import ManualAddButton from './components/ManualAddButton.vue'
import ConfirmPanel from './components/ConfirmPanel.vue'

const api = useQuizApi()
const generation = useGeneration()
const quizList = useQuizList()

const hasQuizzes = computed(() => quizList.quizzes.value.length > 0)

let lastFile: File | null = null
let lastCount = 0

async function handleGenerate(file: File, count: number) {
  lastFile = file
  lastCount = count
  generation.startAnalyzing()

  try {
    // シミュレーション: 少し待ってからgeneratingに遷移
    setTimeout(() => {
      if (generation.stage.value === 'analyzing') {
        generation.startGenerating()
      }
    }, 1500)

    const response = await api.generateFromPdf(file, count)
    quizList.setQuizzes(response.quizzes)
    generation.complete()

    if (response.excludedCount > 0) {
      alert(`${response.excludedCount}件の問題がスキーマ不適合のため除外されました。`)
    }
  } catch (error: unknown) {
    const err = error as { error?: string; retryable?: boolean }
    generation.setError(err.error || '問題生成中にエラーが発生しました。')
  }
}

async function handleRetry() {
  if (lastFile && lastCount) {
    await handleGenerate(lastFile, lastCount)
  }
}

async function handleSave(quiz: Quiz) {
  try {
    await quizList.saveQuiz(quiz)
  } catch (error: unknown) {
    const err = error as { error?: string }
    alert(err.error || '保存に失敗しました。')
  }
}

async function handleDelete(id: string) {
  try {
    await quizList.deleteQuiz(id)
  } catch (error: unknown) {
    const err = error as { error?: string }
    alert(err.error || '削除に失敗しました。')
  }
}

async function handleRegenerate(id: string) {
  try {
    await quizList.regenerateQuiz(id)
  } catch (error: unknown) {
    const err = error as { error?: string }
    alert(err.error || '再生成に失敗しました。')
  }
}

async function handleManualAdd() {
  try {
    await quizList.addManual()
  } catch (error: unknown) {
    const err = error as { error?: string }
    alert(err.error || '追加に失敗しました。')
  }
}

async function handleConfirm() {
  try {
    await quizList.confirmAllQuizzes()
  } catch (error: unknown) {
    const err = error as { error?: string }
    alert(err.error || '確定処理に失敗しました。')
  }
}
</script>

<template>
  <div class="app">
    <AppHeader />

    <main class="main-content">
      <UploadPanel @generate="handleGenerate" />

      <GenerationProgress
        :stage="generation.stage.value"
        :error-message="generation.errorMessage.value"
        @retry="handleRetry"
      />

      <ManualAddButton
        :disabled="quizList.isConfirmed.value"
        @add="handleManualAdd"
      />

      <QuizList
        :quizzes="quizList.quizzes.value"
        @save="handleSave"
        @delete="handleDelete"
        @regenerate="handleRegenerate"
      />

      <ConfirmPanel
        :has-quizzes="hasQuizzes"
        :is-confirmed="quizList.isConfirmed.value"
        :errors="quizList.confirmErrors.value"
        @confirm="handleConfirm"
      />
    </main>
  </div>
</template>

<style scoped>
.app {
  min-height: 100vh;
  background: #fafafa;
}

.main-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 1.5rem 3rem;
}
</style>
