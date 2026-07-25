# Unit 1: バックエンド基盤 — Functional Design

## 1. ビジネスロジック設計

### 1.1 QuizService ビジネスルール

| メソッド | ルール |
|----------|--------|
| `generateFromPdf` | PdfService.extractText → 空文字チェック → AiGenerationServiceに委譲 → 結果をリポジトリ保存 |
| `createManual` | バリデーション（必須項目） → status=MANUAL で保存 |
| `update` | 存在チェック → status=CONFIRMED以外のみ更新可 → createdBy=AIならstatus=EDITEDに変更 |
| `delete` | 存在チェック → status=CONFIRMED以外のみ削除可 → リポジトリから削除 |
| `regenerate` | 存在チェック → DocumentContext取得 → AiGenerationService.regenerateSingle → 既存問題を置換 |
| `confirmAll` | 全問題バリデーション → 不備あれば不備リスト返却 → 全通過なら全status=CONFIRMED |
| `findAll` | リポジトリから全件取得（作成日時順） |

### 1.2 PdfService ビジネスルール

| メソッド　　　 | ルール　　　　　　　　　　　　　　　　　　　　　　　　　|
| ----------------| ---------------------------------------------------------|
| `extractText`　| PDFBoxでテキスト抽出 → 全ページを連結して返却　　　　　 |
| `getPageCount` | PDFBoxでページ数取得　　　　　　　　　　　　　　　　　　|
| `validatePdf`　| 拡張子チェック → テキスト抽出 → 0文字ならSCAN_PDFエラー |

### 1.3 確定バリデーションルール

各問題に対して以下を検証:
- `question`: 非空
- `choices`: 要素数 == 4、各要素非空
- `answerIndex`: 0〜3の範囲
- `explanation`: （任意、バリデーション対象外）

## 2. API レスポンス設計

### 2.1 POST /api/quizzes/generate
- Request: `multipart/form-data` — `file` (PDF), `count` (int 1-30)
- Success 200: `{ "quizzes": [...], "excludedCount": 0 }`
- Error 400: `{ "error": "message", "type": "INVALID_FILE" | "SCAN_PDF" | "INVALID_COUNT" }`
- Error 500: `{ "error": "message", "retryable": true }`

### 2.2 POST /api/quizzes
- Request: JSON `{ "question", "choices", "answerIndex", "explanation", "sourcePages" }`
- Success 201: `{ quiz object }`
- Error 400: `{ "error": "Validation failed", "details": [...] }`

### 2.3 PUT /api/quizzes/{id}
- Request: JSON (same as POST)
- Success 200: `{ quiz object with updated status }`
- Error 404: `{ "error": "Quiz not found" }`

### 2.4 DELETE /api/quizzes/{id}
- Success 204: no body
- Error 404: `{ "error": "Quiz not found" }`

### 2.5 POST /api/quizzes/{id}/regenerate
- Success 200: `{ quiz object }`
- Error 404 / 400 (no context available)

### 2.6 POST /api/quizzes/confirm
- Success 200: `{ "confirmedCount": n, "errors": [] }`
- Error 400: `{ "confirmedCount": 0, "errors": [{ "id": "...", "reasons": [...] }] }`

## 3. Code Generation Plan

- [ ] build.gradle.kts — Spring Boot 4.1.0, Java 25, PDFBox依存
- [ ] settings.gradle.kts — プロジェクト名設定
- [ ] application.yaml — サーバー設定、Gemini設定
- [ ] QuizCreatorApplication.java — エントリポイント
- [ ] model/Quiz.java — ドメインモデル
- [ ] model/QuizStatus.java — enum
- [ ] model/CreatedBy.java — enum
- [ ] model/DocumentContext.java — 文書コンテキスト
- [ ] model/dto/GenerateResponse.java — 生成レスポンスDTO
- [ ] model/dto/QuizRequest.java — 問題リクエストDTO
- [ ] model/dto/ConfirmResponse.java — 確定レスポンスDTO
- [ ] repository/InMemoryQuizRepository.java — インメモリリポジトリ
- [ ] service/PdfService.java — PDF解析
- [ ] service/QuizService.java — ビジネスロジック
- [ ] controller/QuizController.java — RESTコントローラー
- [ ] config/WebConfig.java — CORS設定
