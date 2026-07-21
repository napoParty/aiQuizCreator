import { ref, computed } from 'vue'

export function useUpload() {
  const selectedFile = ref<File | null>(null)
  const fileName = ref('')
  const fileError = ref('')
  const questionCount = ref<number | null>(null)
  const countError = ref('')

  const isFileValid = computed(() => selectedFile.value !== null && fileError.value === '')
  const isCountValid = computed(() => {
    const count = questionCount.value
    return count !== null && Number.isInteger(count) && count >= 1 && count <= 30
  })
  const canGenerate = computed(() => isFileValid.value && isCountValid.value)

  function selectFile(file: File | null) {
    fileError.value = ''
    selectedFile.value = null
    fileName.value = ''

    if (!file) return

    if (!file.name.toLowerCase().endsWith('.pdf')) {
      fileError.value = 'PDF以外のファイルはアップロードできません。'
      return
    }

    selectedFile.value = file
    fileName.value = file.name
  }

  function validateCount(value: string) {
    countError.value = ''
    if (value === '') {
      questionCount.value = null
      return
    }

    const num = Number(value)
    if (!Number.isInteger(num) || num < 1 || num > 30) {
      countError.value = '問題数は1〜30の整数で指定してください。'
      questionCount.value = null
      return
    }

    questionCount.value = num
  }

  function reset() {
    selectedFile.value = null
    fileName.value = ''
    fileError.value = ''
    questionCount.value = null
    countError.value = ''
  }

  return {
    selectedFile,
    fileName,
    fileError,
    questionCount,
    countError,
    isFileValid,
    isCountValid,
    canGenerate,
    selectFile,
    validateCount,
    reset
  }
}
