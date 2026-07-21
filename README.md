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

### 前提条件

以下のいずれかの環境が必要です。

**Docker で動かす場合（推奨・簡単）:**

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) がインストール済みであること
  - Windows / macOS: 公式サイトからインストーラーをダウンロードして実行
  - インストール後、Docker Desktop アプリを起動しておく

**ローカルで動かす場合:**

- Java 21 以上（[Eclipse Temurin](https://adoptium.net/) 推奨）
- Node.js 20 以上（[公式サイト](https://nodejs.org/) から LTS 版をインストール）
- Git

### Gemini API キーの取得

AI による問題生成を利用するには、Google の Gemini API キーが必要です。

1. [Google AI Studio](https://aistudio.google.com/apikey) にアクセス
2. Google アカウントでログイン
3. 「Create API Key」をクリック
4. 表示されたキーをコピーして控えておく（後で使います）

> APIキーがなくてもアプリは起動できます。その場合はダミーデータが返されるモードで動作します。

---

### 方法1: Docker で起動する（推奨）

最も簡単な方法です。Java や Node.js のインストールは不要です。

#### 手順

1. **リポジトリをクローン**

```bash
git clone https://github.com/napoParty/aiQuestionCreator.git
cd aiQuestionCreator
```

2. **環境変数ファイルを作成**

プロジェクトのルートディレクトリに `.env` ファイルを作成し、APIキーを記入します。

```bash
# macOS / Linux の場合
echo "GEMINI_API_KEY=ここにコピーしたAPIキーを貼り付け" > .env

# Windows (PowerShell) の場合
"GEMINI_API_KEY=ここにコピーしたAPIキーを貼り付け" | Out-File -Encoding utf8 .env
```

または、テキストエディタで `.env` という名前のファイルを作成し、以下の内容を書いて保存します：

```
GEMINI_API_KEY=ここにコピーしたAPIキーを貼り付け
```

3. **Docker Desktop が起動していることを確認**

タスクバー（macOS はメニューバー）に Docker のアイコンが表示されていれば OK です。

4. **アプリを起動**

```bash
docker compose up --build
```

初回はイメージのダウンロードとビルドに数分かかります。
`frontend-1  | ... start` のようなログが表示されたら準備完了です。

5. **ブラウザでアクセス**

- http://localhost — アプリ画面が表示されます

6. **終了するとき**

ターミナルで `Ctrl + C` を押すと停止します。

```bash
# コンテナを完全に削除したい場合
docker compose down
```

---

### 方法2: ローカル開発環境で起動する

コードを編集しながら動作確認したい場合はこちらの方法を使います。

#### 手順

1. **リポジトリをクローン**

```bash
git clone https://github.com/napoParty/aiQuestionCreator.git
cd aiQuestionCreator
```

2. **Backend を起動**

```bash
cd backend
```

環境変数ファイルを作成します：

```bash
echo "GEMINI_API_KEY=ここにAPIキーを貼り付け" > .env
```

サーバーを起動します：

```bash
# macOS / Linux
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

初回は依存ライブラリのダウンロードに数分かかります。
`Started QuizCreatorApplication` と表示されたら起動完了です。

3. **Frontend を起動（別のターミナルを開く）**

```bash
cd frontend
npm install    # 初回のみ。パッケージをインストール
npm run dev    # 開発サーバーを起動
```

`Local: http://localhost:5173/` と表示されたら準備完了です。

4. **ブラウザでアクセス**

- http://localhost:5173 — アプリ画面が表示されます

> ローカル開発時は Vite の開発サーバーが `/api/` へのリクエストを自動的に Backend（ポート8080）に転送します。

5. **終了するとき**

それぞれのターミナルで `Ctrl + C` を押すと停止します。

---

### APIキーなしで試す

`GEMINI_API_KEY` を設定しない（`.env` ファイルを作らない）場合でも、アプリは正常に起動します。

- 問題生成をリクエストすると「【スタブ】サンプル問題」というダミーデータが返されます
- UI の動作確認やレイアウトの確認に便利です
- 後から `.env` ファイルを追加してアプリを再起動すれば、いつでも AI 生成に切り替えられます

---

### トラブルシューティング

| 症状 | 対処法 |
|------|--------|
| `docker: command not found` | Docker Desktop をインストールしてください |
| `Cannot connect to the Docker daemon` | Docker Desktop アプリが起動しているか確認してください |
| `port is already in use` | 別のアプリがポート80/8080を使っています。そのアプリを停止するか、`docker-compose.yml` のポート番号を変更してください |
| `./gradlew: Permission denied` | `chmod +x gradlew` を実行してください |
| Gradle ビルドで Java が見つからない | Java 21 がインストールされているか確認: `java -version` |
| `npm: command not found` | Node.js をインストールしてください |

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
