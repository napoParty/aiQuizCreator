# AI Quiz Creator

PDFドキュメントをアップロードすると、Gemini AIが内容を分析し、4択問題を自動生成するWebアプリケーション。

## アーキテクチャ

```
┌─────────────────┐        ┌─────────────────┐        ┌─────────────────┐
│    Frontend     │  /api/  │    Backend      │        │   Gemini API    │
│  Vue 3 + Vite  │───────▶│  Spring Boot 4  │───────▶│  (外部サービス)  │
│   nginx配信     │◀───────│  Java 21        │◀───────│                 │
└─────────────────┘        └─────────────────┘        └─────────────────┘
     :80                        :8080
```

## 技術スタック

| 層 | 技術 |
|---|---|
| Frontend | Vue 3, TypeScript, Vite |
| Backend | Spring Boot 4.1, Java 21, Gradle |
| AI | Google Gemini API (gemini-2.0-flash-lite) |
| PDF解析 | Apache PDFBox 3.0 |
| コンテナ | Docker, Docker Compose |

## 主要機能

- **PDF → 問題自動生成**: PDFアップロード → 文書要約 → 4択問題生成（2段階パイプライン）
- **問題編集**: 生成された問題の選択肢・解説を手動修正
- **再生成**: 気に入らない問題を個別に再生成
- **手動追加**: AI生成に頼らず問題を手動作成
- **一括確定**: レビュー後に全問題を確定

## API エンドポイント

| Method | Path | 説明 |
|--------|------|------|
| POST | `/api/quizzes/generate` | PDFから問題生成 |
| GET | `/api/quizzes` | 問題一覧取得 |
| POST | `/api/quizzes` | 手動問題作成 |
| PUT | `/api/quizzes/{id}` | 問題更新 |
| DELETE | `/api/quizzes/{id}` | 問題削除 |
| POST | `/api/quizzes/{id}/regenerate` | 個別再生成 |
| POST | `/api/quizzes/confirm` | 全問題確定 |

## セットアップ

### Docker（推奨）

```bash
# 環境変数を設定
echo "GEMINI_API_KEY=your-api-key" > .env

# 起動
docker compose up --build
```

- Frontend: http://localhost
- Backend: http://localhost:8080

### ローカル開発

```bash
# Backend
cd backend
echo "GEMINI_API_KEY=your-api-key" > .env
./gradlew bootRun

# Frontend（別ターミナル）
cd frontend
npm install
npm run dev
```

- Frontend: http://localhost:5173（Vite dev server、APIは8080にプロキシ）

### APIキーなしで起動

`GEMINI_API_KEY`を設定しない場合、スタブサービスにフォールバックし、ダミーの問題データが返されます。UI動作確認に利用できます。

## ディレクトリ構成

```
aiQuestionCreator/
├── backend/          # Spring Boot API
│   ├── src/main/java/com/example/quizcreator/
│   │   ├── client/       # Gemini APIクライアント
│   │   ├── config/       # 設定クラス
│   │   ├── controller/   # REST API
│   │   ├── model/        # ドメインモデル
│   │   ├── repository/   # インメモリリポジトリ
│   │   └── service/      # ビジネスロジック
│   └── Dockerfile
├── frontend/         # Vue 3 SPA
│   ├── src/
│   │   ├── components/   # UIコンポーネント
│   │   ├── composables/  # ロジック（API通信等）
│   │   └── types/        # TypeScript型定義
│   ├── nginx.conf
│   └── Dockerfile
├── docker-compose.yml
└── aidlc-docs/       # 設計ドキュメント
```
