<script setup lang="ts">
import type { Quiz } from '../types/quiz'
import QuizItem from './QuizItem.vue'

defineProps<{
  quizzes: Quiz[]
}>()

const emit = defineEmits<{
  save: [quiz: Quiz]
  delete: [id: string]
  regenerate: [id: string]
}>()
</script>

<template>
  <section v-if="quizzes.length > 0" class="quiz-list" aria-label="問題一覧">
    <h2>問題一覧 ({{ quizzes.length }}問)</h2>
    <QuizItem
      v-for="(quiz, index) in quizzes"
      :key="quiz.id"
      :quiz="quiz"
      :index="index"
      @save="emit('save', $event)"
      @delete="emit('delete', $event)"
      @regenerate="emit('regenerate', $event)"
    />
  </section>
</template>

<style scoped>
.quiz-list {
  margin-bottom: 1.5rem;
}

.quiz-list h2 {
  font-size: 1.2rem;
  margin: 0 0 1rem;
  color: #333;
}
</style>
