# Unit 3: フロントエンド — Functional Design

## 1. 画面フロー

```
[アプリ起動]
    │
    ▼
┌──────────────────────────────────────────┐
│ UploadPanel                              │
│ - PDF選択 → ファイル名・ページ数表示     │
│ - 問題数入力 (1-30)                      │
│ - 生成ボタン (バリデーションOK時のみ有効) │
└──────────────────────────────────────────┘
    │ 生成実行
    ▼
┌──────────────────────────────────────────┐
│ GenerationProgress                       │
│ - 第1段階: 文書分析中...                 │
│ - 第2段階: 問題生成中...                 │
│ - 完了 / エラー（再試行ボタン）          │
└──────────────────────────────────────────┘
    │ 完了
    ▼
┌──────────────────────────────────────────┐
│ QuizList                                 │
│ ┌─ ManualAddButton ─┐                   │
│ │ 「+ 手動で追加」   │                   │
│ └────────────────────┘                   │
│ ┌─ QuizItem ─────────────────────────┐   │
│ │ [AI] / [手動]  ステータスバッジ    │   │
│ │ 問題文 (インライン編集)            │   │
│ │ ChoiceEditor (並び替え可能)        │   │
│ │ 解説・出典ページ                   │   │
│ │ [再生成] [削除]                    │   │
│ └────────────────────────────────────┘   │
│ ...                                      │
└──────────────────────────────────────────┘
    │
    ▼
┌──────────────────────────────────────────┐
│ ConfirmPanel                             │
│ - 確定ボタン                             │
│ - バリデーション結果表示                 │
└──────────────────────────────────────────┘
```

## 2. コンポーネント責務

| コンポーネント | 責務 |
|---------------|------|
| App.vue | ルートレイアウト、状態管理の統合 |
| AppHeader.vue | タイトル表示、モック注記 |
| UploadPanel.vue | PDF選択、問題数入力、バリデーション、生成トリガー |
| GenerationProgress.vue | 生成進捗（段階表示）、エラー/再試行 |
| QuizList.vue | 問題一覧表示、各QuizItemの列挙 |
| QuizItem.vue | 個別問題表示/編集切替、削除・再生成 |
| ChoiceEditor.vue | 選択肢4つの編集、ドラッグ並替、正解追従 |
| ManualAddButton.vue | 手動追加ボタン |
| ConfirmPanel.vue | 確定実行、バリデーション結果表示 |

## 3. 状態管理設計

Composableベース（Pinia不使用）:
- `useQuizList`: reactive問題リスト、CRUD操作
- `useUpload`: ファイル状態、バリデーション
- `useGeneration`: 生成進捗、エラー状態
- `useQuizApi`: REST API通信

## 4. Code Generation Plan

- [ ] package.json
- [ ] vite.config.ts
- [ ] index.html
- [ ] src/main.ts
- [ ] src/types/quiz.ts
- [ ] src/composables/useQuizApi.ts
- [ ] src/composables/useUpload.ts
- [ ] src/composables/useQuizList.ts
- [ ] src/composables/useGeneration.ts
- [ ] src/App.vue
- [ ] src/components/AppHeader.vue
- [ ] src/components/UploadPanel.vue
- [ ] src/components/GenerationProgress.vue
- [ ] src/components/QuizList.vue
- [ ] src/components/QuizItem.vue
- [ ] src/components/ChoiceEditor.vue
- [ ] src/components/ManualAddButton.vue
- [ ] src/components/ConfirmPanel.vue
- [ ] src/assets/main.css
