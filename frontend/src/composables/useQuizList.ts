import { ref } from 'vue'
import type { Quiz, ConfirmResponse, ValidationError } from '../types/quiz'
import { useQuizApi } from './useQuizApi'

export function useQuizList() {
  const quizzes = ref<Quiz[]>([])
  const confirmErrors = ref<ValidationError[]>([])
  const isConfirmed = ref(false)
  const api = useQuizApi()

  function setQuizzes(items: Quiz[]) {
    quizzes.value = items
    confirmErrors.value = []
    isConfirmed.value = false
  }

  function addQuiz(quiz: Quiz) {
    // 先頭に追加
    quizzes.value.unshift(quiz)
  }

  function updateQuizInList(updated: Quiz) {
    const index = quizzes.value.findIndex(q => q.id === updated.id)
    if (index !== -1) {
      quizzes.value[index] = updated
    }
  }

  function removeQuiz(id: string) {
    quizzes.value = quizzes.value.filter(q => q.id !== id)
  }

  async function loadAll() {
    const items = await api.fetchAll()
    quizzes.value = items
  }

  async function saveQuiz(quiz: Quiz) {
    const payload = {
      question: quiz.question,
      choices: quiz.choices,
      answerIndex: quiz.answerIndex,
      explanation: quiz.explanation,
      sourcePages: quiz.sourcePages
    }
    const updated = await api.updateQuiz(quiz.id, payload)
    updateQuizInList(updated)
    return updated
  }

  async function deleteQuiz(id: string) {
    await api.deleteQuiz(id)
    removeQuiz(id)
  }

  async function regenerateQuiz(id: string) {
    const regenerated = await api.regenerateQuiz(id)
    updateQuizInList(regenerated)
    return regenerated
  }

  async function addManual() {
    const emptyQuiz = {
      question: '',
      choices: ['', '', '', ''],
      answerIndex: 0,
      explanation: '',
      sourcePages: [] as number[]
    }
    const created = await api.createManual(emptyQuiz)
    addQuiz(created)
    return created
  }

  async function confirmAllQuizzes(): Promise<ConfirmResponse> {
    const result = await api.confirmAll()
    if (result.errors.length === 0) {
      // 全問題を確定状態に更新
      quizzes.value = quizzes.value.map(q => ({ ...q, status: 'CONFIRMED' as const }))
      isConfirmed.value = true
      confirmErrors.value = []
    } else {
      confirmErrors.value = result.errors
    }
    return result
  }

  return {
    quizzes,
    confirmErrors,
    isConfirmed,
    setQuizzes,
    addQuiz,
    updateQuizInList,
    removeQuiz,
    loadAll,
    saveQuiz,
    deleteQuiz,
    regenerateQuiz,
    addManual,
    confirmAllQuizzes
  }
}
