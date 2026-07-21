# Units Generation

## ユニット分割

本プロジェクトを以下の3ユニットに分割し、順次実装する。

---

### Unit 1: バックエンド基盤

**スコープ**: Spring Bootプロジェクト構築、ドメインモデル、インメモリリポジトリ、REST APIエンドポイント、PDF解析サービス

**成果物**:
- [x] Gradle (Kotlin DSL) プロジェクト設定
- [x] ドメインモデル（Quiz, QuizStatus, CreatedBy, DocumentContext）
- [x] DTO（GenerateRequest, GenerateResponse, QuizRequest, ConfirmResponse）
- [x] InMemoryQuizRepository
- [x] PdfService（PDFBox利用）
- [x] QuizService（CRUD + 確定ロジック）
- [x] QuizController（全REST API）
- [x] WebConfig（CORS設定）
- [x] application.yaml
- [x] QuizCreatorApplication（エントリポイント）

**依存関係**: なし（最初に実装）

---

### Unit 2: AI生成サービス

**スコープ**: Gemini API連携、2段階生成ロジック、プロンプト設計、スキーマバリデーション

**成果物**:
- [x] GeminiConfig（APIキー管理）
- [x] GeminiApiClient（HTTP通信、リトライ）
- [x] AiGenerationService（2段階生成 + 再生成）
- [x] プロンプトテンプレート（要約用 + 問題生成用）
- [x] スキーマバリデーションロジック

**依存関係**: Unit 1のドメインモデル・リポジトリを使用

---

### Unit 3: フロントエンド

**スコープ**: Vue 3プロジェクト構築、全画面コンポーネント、API連携、状態管理

**成果物**:
- [x] Vite + Vue 3 プロジェクト設定
- [x] 型定義（quiz.ts）
- [x] API クライアント（useQuizApi.ts）
- [x] UploadPanel.vue（PDF選択 + 問題数入力 + 生成ボタン）
- [x] GenerationProgress.vue（進捗表示）
- [x] QuizList.vue（問題一覧）
- [x] QuizItem.vue（インライン編集）
- [x] ChoiceEditor.vue（選択肢編集 + 並替）
- [x] ManualAddButton.vue（手動追加）
- [x] ConfirmPanel.vue（確定 + バリデーション結果）
- [x] AppHeader.vue（ヘッダー）
- [x] App.vue（ルートコンポーネント）
- [x] main.css（スタイル）

**依存関係**: Unit 1・2のバックエンドAPIが動作していること

---

## 実行順序

```
Unit 1 (バックエンド基盤) → Unit 2 (AI生成サービス) → Unit 3 (フロントエンド)
```

各ユニットは Functional Design → Code Generation の順で実行する。
