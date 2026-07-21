export interface Quiz {
  id: string
  createdBy: 'AI' | 'MANUAL'
  question: string
  choices: string[]
  answerIndex: number
  explanation: string
  sourcePages: number[]
  status: 'GENERATED' | 'EDITED' | 'MANUAL' | 'CONFIRMED'
  createdAt?: string
}

export interface GenerateResponse {
  quizzes: Quiz[]
  excludedCount: number
}

export interface ConfirmResponse {
  confirmedCount: number
  errors: ValidationError[]
}

export interface ValidationError {
  id: string
  reasons: string[]
}

export interface ApiError {
  error: string
  type?: string
  retryable?: boolean
}
