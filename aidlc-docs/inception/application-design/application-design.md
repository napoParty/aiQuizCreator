# Application Design

## 1. システム全体構成

```
┌─────────────────────────────────────────────────────┐
│                    Client (Browser)                   │
│  ┌───────────────────────────────────────────────┐  │
│  │           Vue 3 SPA (Vite)                    │  │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────────┐  │  │
│  │  │ Upload   │ │ QuizList │ │ QuizEditor   │  │  │
│  │  │ Panel    │ │ View     │ │ (Inline)     │  │  │
│  │  └──────────┘ └──────────┘ └──────────────┘  │  │
│  │        │             │             │          │  │
│  │  ┌─────────────────────────────────────────┐  │  │
│  │  │         Composables / API Client        │  │  │
│  │  └─────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
                          │ HTTP (REST)
                          ▼
┌─────────────────────────────────────────────────────┐
│              Spring Boot 4.1.0 (Java 25)             │
│  ┌───────────────────────────────────────────────┐  │
│  │              REST Controller Layer             │  │
│  │  ┌──────────────────┐ ┌────────────────────┐  │  │
│  │  │ QuizController   │ │ (ExceptionHandler) │  │  │
│  │  └──────────────────┘ └────────────────────┘  │  │
│  ├───────────────────────────────────────────────┤  │
│  │              Service Layer                     │  │
│  │  ┌──────────┐ ┌────────────┐ ┌────────────┐  │  │
│  │  │ QuizSvc  │ │ PdfSvc     │ │ AiGenSvc   │  │  │
│  │  └──────────┘ └────────────┘ └────────────┘  │  │
│  ├───────────────────────────────────────────────┤  │
│  │              Infrastructure Layer              │  │
│  │  ┌──────────────┐ ┌────────────────────────┐  │  │
│  │  │ InMemoryRepo │ │ GeminiApiClient        │  │  │
│  │  └──────────────┘ └────────────────────────┘  │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │   Gemini 3.1 Flash    │
              │   (External API)      │
              └───────────────────────┘
```

## 2. バックエンド コンポーネント設計

### 2.1 レイヤー構成

| レイヤー　 | パッケージ　　　　　　　　　　　　　 | 責務　　　　　　　　　　　　　　　　　　　　　 |
| ------------| --------------------------------------| ------------------------------------------------|
| Controller | `com.example.quizcreator.controller` | HTTP リクエスト/レスポンス処理、バリデーション |
| Service　　| `com.example.quizcreator.service`　　| ビジネスロジック　　　　　　　　　　　　　　　 |
| Repository | `com.example.quizcreator.repository` | データアクセス（インメモリ）　　　　　　　　　 |
| Model　　　| `com.example.quizcreator.model`　　　| ドメインモデル、DTO　　　　　　　　　　　　　　|
| Client　　 | `com.example.quizcreator.client`　　 | 外部API通信（Gemini）　　　　　　　　　　　　　|
| Config　　 | `com.example.quizcreator.config`　　 | アプリケーション設定　　　　　　　　　　　　　 |

### 2.2 主要コンポーネント

#### QuizController
- `POST /api/quizzes/generate` — PDF受取＋AI生成実行
- `POST /api/quizzes` — 手動問題追加
- `POST /api/quizzes/{id}/regenerate` — 個別再生成
- `GET /api/quizzes` — 一覧取得
- `PUT /api/quizzes/{id}` — 更新
- `DELETE /api/quizzes/{id}` — 削除
- `POST /api/quizzes/confirm` — 全問題確定

#### QuizService
- `generateFromPdf(file, count)` — PDF解析 → AI生成 → 保存
- `createManual(quiz)` — 手動問題作成
- `regenerate(id)` — 個別再生成（コンテキスト保持）
- `update(id, quiz)` — 問題更新（ステータス自動変更）
- `delete(id)` — 問題削除
- `confirmAll()` — 全問題バリデーション＋確定
- `findAll()` — 一覧取得

#### PdfService
- `extractText(file)` — PDFからテキスト抽出
- `getPageCount(file)` — ページ数取得
- `validatePdf(file)` — PDF妥当性チェック

#### AiGenerationService
- `generateQuizzes(text, count)` — 2段階生成メインフロー
- `summarizeDocument(text)` — 第1段階: 文書要約
- `generateQuestions(summary, text, count)` — 第2段階: 問題生成
- `regenerateSingle(text, existingQuiz)` — 単一問題再生成
- `validateSchema(json)` — 生成結果のスキーマバリデーション

#### GeminiApiClient
- `call(prompt)` — Gemini API呼出（リトライ付き）
- APIキー管理（環境変数から読込）

#### InMemoryQuizRepository
- `ConcurrentHashMap<UUID, Quiz>` によるスレッドセーフな永続化
- 文書コンテキスト保持（再生成用）

### 2.3 ドメインモデル

```java
// Quiz.java
record Quiz(
    UUID id,
    CreatedBy createdBy,     // AI, MANUAL
    String question,
    List<String> choices,    // 常に4つ
    int answerIndex,         // 0-3
    String explanation,
    List<Integer> sourcePages,
    QuizStatus status        // GENERATED, EDITED, MANUAL, CONFIRMED
)

// DocumentContext.java（再生成用に保持）
record DocumentContext(
    String fullText,
    String summary,
    String fileName
)
```

## 3. フロントエンド コンポーネント設計

### 3.1 ページ構成

単一ページアプリケーション（SPA）として、1画面で全フローを完結。

```
App.vue
├── AppHeader.vue              — ヘッダー（タイトル＋モック注記）
├── UploadPanel.vue            — PDFアップロード＋問題数指定＋生成ボタン
├── GenerationProgress.vue     — 生成進捗表示
├── QuizList.vue               — 問題一覧
│   └── QuizItem.vue           — 個別問題（表示/編集切替）
│       └── ChoiceEditor.vue   — 選択肢編集＋並び替え
├── ManualAddButton.vue        — 手動追加ボタン
└── ConfirmPanel.vue           — 確定ボタン＋バリデーション結果
```

### 3.2 Composables

| Composable      | 責務　　　　　　　　　　　　　 |
| -----------------| --------------------------------|
| `useQuizApi`    | REST API通信（axios/fetch）　　|
| `useUpload`     | ファイルアップロード状態管理　 |
| `useQuizList`   | 問題一覧の状態管理（reactive） |
| `useGeneration` | 生成進捗追跡　　　　　　　　　 |

### 3.3 状態管理

Vue 3の `reactive` / `ref` をComposableで管理。Pinia/Vuexは使用しない（モックアップの規模では不要）。

## 4. 通信設計

### 4.1 API呼出フロー

```
[Upload] → POST /api/quizzes/generate (multipart: file + count)
         ← 200: { quizzes: [...], excluded: 0 }
         ← 400: { error: "...", type: "SCAN_PDF" | "EMPTY_TEXT" }
         ← 500: { error: "...", retryable: true }

[Manual] → POST /api/quizzes (JSON body)
         ← 201: { quiz: {...} }

[Edit]   → PUT /api/quizzes/{id} (JSON body)
         ← 200: { quiz: {...} }

[Delete]  → DELETE /api/quizzes/{id}
          ← 204: (no content)

[Regen]  → POST /api/quizzes/{id}/regenerate
         ← 200: { quiz: {...} }

[Confirm] → POST /api/quizzes/confirm
          ← 200: { confirmed: 10, errors: [] }
          ← 400: { confirmed: 0, errors: [{id, reasons}] }
```

### 4.2 CORS設定
開発時: フロントエンド(Vite devserver :5173) → バックエンド(:8080) のクロスオリジン許可。

## 5. プロジェクトディレクトリ構成

```
aiQuizCreator/
├── backend/                          # Spring Boot
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── src/
│       └── main/
│           ├── java/com/example/quizcreator/
│           │   ├── QuizCreatorApplication.java
│           │   ├── config/
│           │   │   ├── WebConfig.java
│           │   │   └── GeminiConfig.java
│           │   ├── controller/
│           │   │   └── QuizController.java
│           │   ├── service/
│           │   │   ├── QuizService.java
│           │   │   ├── PdfService.java
│           │   │   └── AiGenerationService.java
│           │   ├── client/
│           │   │   └── GeminiApiClient.java
│           │   ├── repository/
│           │   │   └── InMemoryQuizRepository.java
│           │   └── model/
│           │       ├── Quiz.java
│           │       ├── QuizStatus.java
│           │       ├── CreatedBy.java
│           │       ├── DocumentContext.java
│           │       └── dto/
│           │           ├── GenerateRequest.java
│           │           ├── GenerateResponse.java
│           │           ├── QuizRequest.java
│           │           └── ConfirmResponse.java
│           └── resources/
│               └── application.yaml
├── frontend/                         # Vue 3
│   ├── package.json
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── components/
│       │   ├── AppHeader.vue
│       │   ├── UploadPanel.vue
│       │   ├── GenerationProgress.vue
│       │   ├── QuizList.vue
│       │   ├── QuizItem.vue
│       │   ├── ChoiceEditor.vue
│       │   ├── ManualAddButton.vue
│       │   └── ConfirmPanel.vue
│       ├── composables/
│       │   ├── useQuizApi.ts
│       │   ├── useUpload.ts
│       │   ├── useQuizList.ts
│       │   └── useGeneration.ts
│       ├── types/
│       │   └── quiz.ts
│       └── assets/
│           └── main.css
└── aidlc-docs/                       # AI-DLC ドキュメント
```
