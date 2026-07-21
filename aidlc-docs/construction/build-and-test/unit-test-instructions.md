# ユニットテスト手順

## バックエンド（JUnit 5）

### テスト実行

```bash
cd backend
./gradlew test
```

### テスト対象と観点

| クラス | テスト観点 |
|--------|-----------|
| QuizService | CRUD操作、バリデーション、ステータス遷移、確定ロジック |
| PdfService | PDF拡張子チェック、テキスト抽出（正常/空文字） |
| InMemoryQuizRepository | 保存・取得・削除・ソート順 |
| QuizController | HTTPステータスコード、エラーレスポンス形式 |
| GeminiAiGenerationService | スキーマバリデーション、JSON解析、プロンプト生成 |

### 主要テストケース

**QuizServiceTest**:
- `generateFromPdf_validPdf_returnsQuizzes` — 正常PDF → 問題生成
- `generateFromPdf_nonPdf_throwsException` — PDF以外 → エラー
- `generateFromPdf_emptyText_throwsException` — テキスト0文字 → エラー
- `createManual_validRequest_createsQuiz` — 手動作成正常
- `createManual_missingFields_throwsException` — 必須項目不足
- `update_existingQuiz_updatesAndChangesStatus` — AI生成→EDITED
- `update_confirmedQuiz_throwsException` — 確定済み編集不可
- `delete_existingQuiz_removes` — 削除正常
- `delete_confirmedQuiz_throwsException` — 確定済み削除不可
- `confirmAll_allValid_confirmsAll` — 全問題確定
- `confirmAll_invalidExists_returnsErrors` — 不備あり→エラーリスト

**PdfServiceTest**:
- `validatePdf_pdfFile_passes` — .pdf → OK
- `validatePdf_nonPdfFile_throwsException` — .txt → エラー
- `extractText_validPdf_returnsText` — テキスト抽出

**GeminiAiGenerationServiceTest**:
- `parseQuizResponse_validJson_returnsList` — 正常JSON解析
- `parseQuizResponse_missingFields_excludesInvalid` — 不完全問題除外
- `parseQuizResponse_markdownWrapped_extractsJson` — ```json```対応
- `parseQuizResponse_invalidJson_returnsEmpty` — 不正JSON→空リスト

## フロントエンド

### テスト実行

現時点ではフロントエンドのユニットテストフレームワークは未導入。
必要に応じて以下で導入可能:

```bash
cd frontend
npm install -D vitest @vue/test-utils happy-dom
```

### テスト対象と観点

| Composable/Component | テスト観点 |
|---------------------|-----------|
| useUpload | ファイルバリデーション、問題数バリデーション |
| useQuizList | 追加/更新/削除の状態管理 |
| ChoiceEditor | 並び替え時の正解追従ロジック |
| UploadPanel | 生成ボタンの有効/無効条件 |
