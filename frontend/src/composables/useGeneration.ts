import { ref } from 'vue'

export type GenerationStage = 'idle' | 'analyzing' | 'generating' | 'complete' | 'error'

export function useGeneration() {
  const stage = ref<GenerationStage>('idle')
  const errorMessage = ref('')

  function startAnalyzing() {
    stage.value = 'analyzing'
    errorMessage.value = ''
  }

  function startGenerating() {
    stage.value = 'generating'
  }

  function complete() {
    stage.value = 'complete'
  }

  function setError(message: string) {
    stage.value = 'error'
    errorMessage.value = message
  }

  function reset() {
    stage.value = 'idle'
    errorMessage.value = ''
  }

  return {
    stage,
    errorMessage,
    startAnalyzing,
    startGenerating,
    complete,
    setError,
    reset
  }
}
