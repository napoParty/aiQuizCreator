# Build and Test Summary

## 成果物一覧

### バックエンド (backend/)
| ファイル　　　　　　　　　　　　　　　　 | 説明　　　　　　　　　　　　　　 |
| ------------------------------------------| ----------------------------------|
| `build.gradle.kts`　　　　　　　　　　　 | Gradle Kotlin DSL ビルド設定　　 |
| `settings.gradle.kts`　　　　　　　　　　| プロジェクト名設定　　　　　　　 |
| `src/main/resources/application.yaml`　　| アプリ設定（ポート、Gemini設定） |
| `QuizCreatorApplication.java`　　　　　　| Spring Boot エントリポイント　　 |
| `model/Quiz.java`　　　　　　　　　　　　| ドメインモデル　　　　　　　　　 |
| `model/QuizStatus.java`　　　　　　　　　| ステータスenum　　　　　　　　　 |
| `model/CreatedBy.java`　　　　　　　　　 | 作成方法enum　　　　　　　　　　 |
| `model/DocumentContext.java`　　　　　　 | 文書コンテキスト（再生成用）　　 |
| `model/dto/QuizRequest.java`　　　　　　 | リクエストDTO　　　　　　　　　　|
| `model/dto/GenerateResponse.java`　　　　| 生成レスポンスDTO　　　　　　　　|
| `model/dto/ConfirmResponse.java`　　　　 | 確定レスポンスDTO　　　　　　　　|
| `repository/InMemoryQuizRepository.java` | インメモリリポジトリ　　　　　　 |
| `service/PdfService.java`　　　　　　　　| PDF解析サービス　　　　　　　　　|
| `service/QuizService.java`　　　　　　　 | ビジネスロジック　　　　　　　　 |
| `service/AiGenerationService.java`　　　 | AI生成インターフェース　　　　　 |
| `service/StubAiGenerationService.java`　 | スタブ実装（APIキー未設定時）　　|
| `service/GeminiAiGenerationService.java` | Gemini API実装　　　　　　　　　 |
| `client/GeminiApiClient.java`　　　　　　| API通信クライアント　　　　　　　|
| `config/GeminiConfig.java`　　　　　　　 | Gemini設定　　　　　　　　　　　 |
| `config/WebConfig.java`　　　　　　　　　| CORS設定　　　　　　　　　　　　 |

### フロントエンド (frontend/)
| ファイル | 説明 |
|---------|------|
| `package.json` | npm設定 |
| `vite.config.ts` | Vite設定（プロキシ含む） |
| `tsconfig.json` / `tsconfig.node.json` | TypeScript設定 |
| `index.html` | HTMLエントリ |
| `src/main.ts` | Vueアプリエントリ |
| `src/App.vue` | ルートコンポーネント |
| `src/types/quiz.ts` | 型定義 |
| `src/composables/useQuizApi.ts` | API通信 |
| `src/composables/useUpload.ts` | アップロード状態管理 |
| `src/composables/useQuizList.ts` | 問題一覧状態管理 |
| `src/composables/useGeneration.ts` | 生成進捗管理 |
| `src/components/AppHeader.vue` | ヘッダー |
| `src/components/UploadPanel.vue` | PDFアップロード |
| `src/components/GenerationProgress.vue` | 生成進捗表示 |
| `src/components/QuizList.vue` | 問題一覧 |
| `src/components/QuizItem.vue` | 問題カード（表示/編集） |
| `src/components/ChoiceEditor.vue` | 選択肢編集（並替対応） |
| `src/components/ManualAddButton.vue` | 手動追加ボタン |
| `src/components/ConfirmPanel.vue` | 確定パネル |
| `src/assets/main.css` | グローバルCSS |

## 要件カバレッジ

| 要件 | 実装状況 |
|------|---------|
| REQ-001: PDFアップロード | ✅ PdfService + UploadPanel |
| REQ-002: 問題数の指定 | ✅ useUpload バリデーション |
| REQ-003: AIによる問題生成 | ✅ GeminiAiGenerationService (2段階) |
| REQ-004: 手動での問題作成 | ✅ createManual + ManualAddButton |
| REQ-005: 生成済み問題の編集 | ✅ QuizItem + ChoiceEditor (並替追従) |
| REQ-006: 問題の確定 | ✅ confirmAll + ConfirmPanel |
| REQ-007: セキュリティ・非機能 | ✅ 環境変数管理、日本語UI、PDF破棄、モック注記 |

## クイックスタート

```bash
# バックエンド起動（スタブモード）
cd backend && gradle wrapper && ./gradlew bootRun

# フロントエンド起動（別ターミナル）
cd frontend && npm install && npm run dev

# ブラウザで http://localhost:5173 を開く
```
