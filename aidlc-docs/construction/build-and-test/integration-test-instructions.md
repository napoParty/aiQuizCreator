# 統合テスト手順

## 概要

バックエンドのREST APIを通じたエンドツーエンドの動作確認手順。

## 前提

- バックエンドが起動済み（`./gradlew bootRun`）
- スタブモード（GEMINI_API_KEY未設定）でも動作確認可能

## テストシナリオ

### シナリオ1: PDF問題生成フロー（スタブモード）

```bash
# 1. テスト用PDFを準備（テキスト入りのPDF）
# 2. 問題生成
curl -X POST http://localhost:8080/api/quizzes/generate \
  -F "file=@test-document.pdf" \
  -F "count=5"

# 期待結果: 200 OK
# { "quizzes": [...], "excludedCount": 0 }

# 3. 一覧確認
curl http://localhost:8080/api/quizzes

# 期待結果: 5件の問題が返却される
```

### シナリオ2: 手動問題作成

```bash
curl -X POST http://localhost:8080/api/quizzes \
  -H "Content-Type: application/json" \
  -d '{
    "question": "テスト問題です",
    "choices": ["選択肢A", "選択肢B", "選択肢C", "選択肢D"],
    "answerIndex": 2,
    "explanation": "Cが正解です",
    "sourcePages": [1, 5]
  }'

# 期待結果: 201 Created
# createdBy: "MANUAL", status: "MANUAL"
```

### シナリオ3: 問題の編集

```bash
# {id} は生成された問題のUUID
curl -X PUT http://localhost:8080/api/quizzes/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "question": "編集後の問題文",
    "choices": ["A修正", "B修正", "C修正", "D修正"],
    "answerIndex": 1,
    "explanation": "編集後の解説",
    "sourcePages": [3]
  }'

# 期待結果: 200 OK
# AI生成問題の場合: status が "EDITED" に変更
```

### シナリオ4: 問題の削除

```bash
curl -X DELETE http://localhost:8080/api/quizzes/{id}

# 期待結果: 204 No Content
```

### シナリオ5: 個別再生成

```bash
curl -X POST http://localhost:8080/api/quizzes/{id}/regenerate

# 期待結果: 200 OK（スタブモード時はスタブ問題が返却）
```

### シナリオ6: 全問題確定

```bash
# 全問題のバリデーションが通る状態で
curl -X POST http://localhost:8080/api/quizzes/confirm

# 期待結果: 200 OK
# { "confirmedCount": n, "errors": [] }
```

### シナリオ7: バリデーションエラー

```bash
# 不完全な問題がある状態で確定実行
curl -X POST http://localhost:8080/api/quizzes/confirm

# 期待結果: 400 Bad Request
# { "confirmedCount": 0, "errors": [{ "id": "...", "reasons": [...] }] }
```

### シナリオ8: エラーケース確認

```bash
# PDF以外のファイル
curl -X POST http://localhost:8080/api/quizzes/generate \
  -F "file=@readme.txt" \
  -F "count=5"
# 期待結果: 400, type: "INVALID_FILE"

# 範囲外の問題数
curl -X POST http://localhost:8080/api/quizzes/generate \
  -F "file=@test.pdf" \
  -F "count=50"
# 期待結果: 400, type: "INVALID_COUNT"

# 存在しないID
curl -X PUT http://localhost:8080/api/quizzes/00000000-0000-0000-0000-000000000000 \
  -H "Content-Type: application/json" \
  -d '{"question":"x","choices":["a","b","c","d"],"answerIndex":0,"explanation":"","sourcePages":[]}'
# 期待結果: 404
```

## フロントエンド統合確認

| 操作 | 期待結果 |
|------|---------|
| PDFアップロード + 生成 | 進捗表示後、問題一覧が表示される |
| 問題のインライン編集 | 保存後にステータスが「編集済み」に変更 |
| 選択肢のドラッグ並替え | 正解表示が追従する |
| 手動追加 | 一覧先頭に空フォームが追加される |
| 問題の削除 | 確認ダイアログ後に一覧から消える |
| 全問題確定 | 全ステータスが「確定済み」に変更 |
| バリデーションエラー | エラー内容が赤字で表示される |
