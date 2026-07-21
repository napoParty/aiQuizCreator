# ビルド手順

## 前提条件

| ツール | バージョン | 確認コマンド |
|--------|-----------|-------------|
| Java | 25 LTS | `java -version` |
| Gradle | 8.x (Wrapperで自動解決) | `./gradlew --version` |
| Node.js | 20.x 以上 | `node --version` |
| npm | 10.x 以上 | `npm --version` |

## 1. バックエンドのビルド

```bash
# プロジェクトルートからbackendディレクトリへ移動
cd backend

# Gradle Wrapperの生成（初回のみ）
gradle wrapper

# ビルド実行
./gradlew build

# 起動（開発用）
./gradlew bootRun
```

**起動確認**:
```bash
curl http://localhost:8080/api/quizzes
# 期待結果: [] (空配列)
```

### 環境変数

| 変数名 | 必須 | 説明 |
|--------|------|------|
| `GEMINI_API_KEY` | 任意 | Gemini APIキー。未設定時はスタブ生成モードで動作 |

**スタブモードで起動**（APIキーなし）:
```bash
./gradlew bootRun
```

**Gemini APIモードで起動**:
```bash
GEMINI_API_KEY=your-api-key-here ./gradlew bootRun
```

## 2. フロントエンドのビルド

```bash
# プロジェクトルートからfrontendディレクトリへ移動
cd frontend

# 依存パッケージのインストール
npm install

# 開発サーバー起動
npm run dev
```

**アクセス確認**:
ブラウザで `http://localhost:5173` を開く

### 本番ビルド

```bash
npm run build
# dist/ ディレクトリに成果物が出力される
```

## 3. 両方同時に起動（開発フロー）

ターミナル1:
```bash
cd backend && ./gradlew bootRun
```

ターミナル2:
```bash
cd frontend && npm run dev
```

Viteのプロキシ設定により、フロントエンドからの `/api/*` リクエストは自動的にバックエンド（:8080）に転送されます。

## トラブルシューティング

| 問題 | 原因 | 解決策 |
|------|------|--------|
| ポート8080が使用中 | 他のプロセスが使用 | `lsof -i :8080` で確認し停止 |
| PDF解析エラー | PDFBox互換性 | PDFがテキストベースか確認 |
| CORS エラー | Vite未経由でアクセス | `localhost:5173` 経由でアクセス |
| Gemini API 401 | キー無効 | `GEMINI_API_KEY` を再確認 |
