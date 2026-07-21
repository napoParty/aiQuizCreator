import type { Quiz, GenerateResponse, ConfirmResponse } from '../types/quiz'

const BASE_URL = '/api/quizzes'

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({ error: 'サーバーエラーが発生しました。' }))
    throw errorData
  }
  if (response.status === 204) {
    return undefined as unknown as T
  }
  return response.json()
}

export function useQuizApi() {

  async function generateFromPdf(file: File, count: number): Promise<GenerateResponse> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('count', count.toString())

    const response = await fetch(`${BASE_URL}/generate`, {
      method: 'POST',
      body: formData
    })
    return handleResponse<GenerateResponse>(response)
  }

  async function createManual(quiz: Omit<Quiz, 'id' | 'createdBy' | 'status' | 'createdAt'>): Promise<Quiz> {
    const response = await fetch(BASE_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(quiz)
    })
    return handleResponse<Quiz>(response)
  }

  async function fetchAll(): Promise<Quiz[]> {
    const response = await fetch(BASE_URL)
    return handleResponse<Quiz[]>(response)
  }

  async function updateQuiz(id: string, quiz: Omit<Quiz, 'id' | 'createdBy' | 'status' | 'createdAt'>): Promise<Quiz> {
    const response = await fetch(`${BASE_URL}/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(quiz)
    })
    return handleResponse<Quiz>(response)
  }

  async function deleteQuiz(id: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/${id}`, {
      method: 'DELETE'
    })
    return handleResponse<void>(response)
  }

  async function regenerateQuiz(id: string): Promise<Quiz> {
    const response = await fetch(`${BASE_URL}/${id}/regenerate`, {
      method: 'POST'
    })
    return handleResponse<Quiz>(response)
  }

  async function confirmAll(): Promise<ConfirmResponse> {
    const response = await fetch(`${BASE_URL}/confirm`, {
      method: 'POST'
    })
    return handleResponse<ConfirmResponse>(response)
  }

  return {
    generateFromPdf,
    createManual,
    fetchAll,
    updateQuiz,
    deleteQuiz,
    regenerateQuiz,
    confirmAll
  }
}
