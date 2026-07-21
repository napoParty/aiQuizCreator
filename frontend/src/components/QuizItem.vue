<script setup lang="ts">
import { ref, computed } from 'vue'
import type { Quiz } from '../types/quiz'
import ChoiceEditor from './ChoiceEditor.vue'

const props = defineProps<{
  quiz: Quiz
  index: number
}>()

const emit = defineEmits<{
  save: [quiz: Quiz]
  delete: [id: string]
  regenerate: [id: string]
}>()

const isEditing = ref(props.quiz.status === 'MANUAL' && props.quiz.question === '')
const editData = ref({ ...props.quiz })
const isProcessing = ref(false)

const statusLabel = computed(() => {
  switch (props.quiz.status) {
    case 'GENERATED': return '生成済み'
    case 'EDITED': return '編集済み'
    case 'MANUAL': return '手動'
    case 'CONFIRMED': return '確定済み'
    default: return props.quiz.status
  }
})

const statusClass = computed(() => `status-${props.quiz.status.toLowerCase()}`)
const isConfirmed = computed(() => props.quiz.status === 'CONFIRMED')

function startEdit() {
  editData.value = { ...props.quiz }
  isEditing.value = true
}

function cancelEdit() {
  isEditing.value = false
  editData.value = { ...props.quiz }
}

function saveEdit() {
  emit('save', { ...editData.value })
  isEditing.value = false
}

function onDelete() {
  if (confirm('この問題を削除しますか？')) {
    emit('delete', props.quiz.id)
  }
}

async function onRegenerate() {
  isProcessing.value = true
  emit('regenerate', props.quiz.id)
  isProcessing.value = false
}

function updateChoices(choices: string[]) {
  editData.value.choices = choices
}

function updateAnswerIndex(index: number) {
  editData.value.answerIndex = index
}
</script>

<template>
  <article class="quiz-item" :class="{ editing: isEditing }">
    <div class="quiz-header">
      <span class="quiz-number">問{{ index + 1 }}</span>
      <span class="badge" :class="props.quiz.createdBy === 'AI' ? 'badge-ai' : 'badge-manual'">
        {{ props.quiz.createdBy === 'AI' ? 'AI生成' : '手動' }}
      </span>
      <span class="badge" :class="statusClass">{{ statusLabel }}</span>
      <div class="quiz-actions" v-if="!isConfirmed">
        <button v-if="!isEditing" class="btn-sm" @click="startEdit">編集</button>
        <button v-if="props.quiz.createdBy === 'AI' && !isEditing" class="btn-sm btn-regen" :disabled="isProcessing" @click="onRegenerate">再生成</button>
        <button v-if="!isEditing" class="btn-sm btn-danger" @click="onDelete">削除</button>
      </div>
    </div>

    <!-- 表示モード -->
    <div v-if="!isEditing" class="quiz-body">
      <p class="question-text">{{ quiz.question || '（問題文なし）' }}</p>
      <ChoiceEditor
        :choices="quiz.choices"
        :answer-index="quiz.answerIndex"
        :disabled="true"
      />
      <p v-if="quiz.explanation" class="explanation">
        <strong>解説:</strong> {{ quiz.explanation }}
      </p>
      <p v-if="quiz.sourcePages?.length" class="source-pages">
        <strong>出典:</strong> p.{{ quiz.sourcePages.join(', p.') }}
      </p>
    </div>

    <!-- 編集モード -->
    <div v-else class="quiz-body editing-body">
      <div class="form-group">
        <label>問題文</label>
        <textarea
          v-model="editData.question"
          rows="3"
          placeholder="問題文を入力してください"
        ></textarea>
      </div>

      <div class="form-group">
        <label>選択肢（ドラッグで並び替え可能）</label>
        <ChoiceEditor
          :choices="editData.choices"
          :answer-index="editData.answerIndex"
          :disabled="false"
          @update:choices="updateChoices"
          @update:answer-index="updateAnswerIndex"
        />
      </div>

      <div class="form-group">
        <label>解説</label>
        <textarea
          v-model="editData.explanation"
          rows="2"
          placeholder="解説を入力してください"
        ></textarea>
      </div>

      <div class="form-group">
        <label>出典ページ（カンマ区切り）</label>
        <input
          type="text"
          :value="editData.sourcePages?.join(', ')"
          @input="editData.sourcePages = ($event.target as HTMLInputElement).value.split(',').map(s => parseInt(s.trim())).filter(n => !isNaN(n))"
          placeholder="例: 3, 12"
        />
      </div>

      <div class="edit-actions">
        <button class="btn-primary" @click="saveEdit">保存</button>
        <button class="btn-secondary" @click="cancelEdit">キャンセル</button>
      </div>
    </div>
  </article>
</template>

<style scoped>
.quiz-item {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1rem;
  background: white;
  transition: box-shadow 0.2s;
}

.quiz-item.editing {
  box-shadow: 0 2px 8px rgba(21, 101, 192, 0.15);
  border-color: #1565c0;
}

.quiz-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.8rem;
  flex-wrap: wrap;
}

.quiz-number {
  font-weight: 700;
  font-size: 1rem;
}

.badge {
  font-size: 0.7rem;
  padding: 0.15rem 0.5rem;
  border-radius: 3px;
  font-weight: 600;
}

.badge-ai { background: #e3f2fd; color: #1565c0; }
.badge-manual { background: #fce4ec; color: #c62828; }
.status-generated { background: #fff3e0; color: #e65100; }
.status-edited { background: #e8f5e9; color: #2e7d32; }
.status-manual { background: #fce4ec; color: #c62828; }
.status-confirmed { background: #e8f5e9; color: #1b5e20; }

.quiz-actions {
  margin-left: auto;
  display: flex;
  gap: 0.3rem;
}

.btn-sm {
  padding: 0.25rem 0.6rem;
  font-size: 0.8rem;
  border: 1px solid #ccc;
  border-radius: 3px;
  background: white;
  cursor: pointer;
}

.btn-sm:hover { background: #f5f5f5; }
.btn-regen { color: #1565c0; border-color: #1565c0; }
.btn-danger { color: #c62828; border-color: #c62828; }
.btn-danger:hover { background: #ffebee; }

.question-text {
  font-size: 1rem;
  margin: 0 0 0.8rem;
  line-height: 1.5;
}

.explanation, .source-pages {
  margin: 0.5rem 0 0;
  font-size: 0.9rem;
  color: #555;
}

.editing-body .form-group {
  margin-bottom: 1rem;
}

.editing-body label {
  display: block;
  font-weight: 600;
  margin-bottom: 0.3rem;
  font-size: 0.9rem;
}

.editing-body textarea,
.editing-body input[type="text"] {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 0.95rem;
  font-family: inherit;
}

.edit-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-primary {
  background: #1565c0;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
}

.btn-primary:hover { background: #0d47a1; }

.btn-secondary {
  background: white;
  color: #555;
  border: 1px solid #ccc;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
}

.btn-secondary:hover { background: #f5f5f5; }
</style>
