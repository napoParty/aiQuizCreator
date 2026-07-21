<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
  choices: string[]
  answerIndex: number
  disabled: boolean
}>()

const emit = defineEmits<{
  'update:choices': [choices: string[]]
  'update:answerIndex': [index: number]
}>()

const dragIndex = ref<number | null>(null)

function updateChoice(index: number, value: string) {
  const newChoices = [...props.choices]
  newChoices[index] = value
  emit('update:choices', newChoices)
}

function setAnswer(index: number) {
  if (!props.disabled) {
    emit('update:answerIndex', index)
  }
}

function onDragStart(index: number) {
  dragIndex.value = index
}

function onDragOver(event: DragEvent) {
  event.preventDefault()
}

function onDrop(targetIndex: number) {
  if (dragIndex.value === null || dragIndex.value === targetIndex) {
    dragIndex.value = null
    return
  }

  const newChoices = [...props.choices]
  const [moved] = newChoices.splice(dragIndex.value, 1)
  newChoices.splice(targetIndex, 0, moved)

  // 正解位置を追従
  let newAnswerIndex = props.answerIndex
  if (dragIndex.value === props.answerIndex) {
    newAnswerIndex = targetIndex
  } else if (dragIndex.value < props.answerIndex && targetIndex >= props.answerIndex) {
    newAnswerIndex = props.answerIndex - 1
  } else if (dragIndex.value > props.answerIndex && targetIndex <= props.answerIndex) {
    newAnswerIndex = props.answerIndex + 1
  }

  emit('update:choices', newChoices)
  emit('update:answerIndex', newAnswerIndex)
  dragIndex.value = null
}
</script>

<template>
  <div class="choice-editor" role="list" aria-label="選択肢">
    <div
      v-for="(choice, index) in choices"
      :key="index"
      class="choice-item"
      :class="{ correct: index === answerIndex, dragging: dragIndex === index }"
      role="listitem"
      :draggable="!disabled"
      @dragstart="onDragStart(index)"
      @dragover="onDragOver"
      @drop="onDrop(index)"
    >
      <span class="drag-handle" v-if="!disabled" aria-hidden="true">⋮⋮</span>
      <label class="choice-label">
        <input
          type="radio"
          :name="'answer-' + $.uid"
          :checked="index === answerIndex"
          :disabled="disabled"
          @change="setAnswer(index)"
        />
        <span class="choice-letter">{{ String.fromCharCode(65 + index) }}</span>
      </label>
      <input
        type="text"
        class="choice-input"
        :value="choice"
        :disabled="disabled"
        :placeholder="'選択肢' + String.fromCharCode(65 + index)"
        @input="updateChoice(index, ($event.target as HTMLInputElement).value)"
      />
      <span v-if="index === answerIndex" class="correct-badge">正解</span>
    </div>
  </div>
</template>

<style scoped>
.choice-editor {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.choice-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.4rem;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  background: white;
  transition: border-color 0.2s, background 0.2s;
}

.choice-item.correct {
  border-color: #4caf50;
  background: #e8f5e9;
}

.choice-item.dragging {
  opacity: 0.5;
}

.drag-handle {
  cursor: grab;
  color: #9e9e9e;
  font-size: 1.2rem;
  user-select: none;
}

.choice-label {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  cursor: pointer;
}

.choice-letter {
  font-weight: 600;
  color: #555;
  min-width: 1.2rem;
}

.choice-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 0.95rem;
  padding: 0.3rem;
  background: transparent;
}

.choice-input:focus {
  background: #fff;
  box-shadow: 0 0 0 2px #1565c0;
  border-radius: 2px;
}

.choice-input:disabled {
  color: #333;
}

.correct-badge {
  background: #4caf50;
  color: white;
  font-size: 0.7rem;
  padding: 0.15rem 0.4rem;
  border-radius: 3px;
  white-space: nowrap;
}
</style>
