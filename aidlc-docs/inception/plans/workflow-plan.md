# ワークフロー計画

## 1. プロジェクト特性分析

| 項目 | 評価 |
|------|------|
| プロジェクトタイプ | グリーンフィールド（新規） |
| 複雑度 | 中〜高（AI連携＋フルスタック） |
| リスク | 低（モックアップ、本番連携なし） |
| 要件明確度 | 高（完全な仕様提供済み） |
| コンポーネント数 | フロントエンド1 + バックエンド1（モノリス構成） |

## 2. ステージ実行計画

### 🔵 INCEPTION PHASE

| ステージ | 判定 | 理由 |
|----------|------|------|
| Workspace Detection | ✅ 完了 | グリーンフィールド判定済み |
| Reverse Engineering | ⏭️ スキップ | グリーンフィールドのため不要 |
| Requirements Analysis | ✅ 完了 | 包括的な仕様が提供済み |
| User Stories | ⏭️ スキップ | ユーザーが完全なユーザーストーリー・受入基準を既に提供済み |
| Workflow Planning | 🔄 実行中 | 本ドキュメント |
| Application Design | ✅ 実行 | 新規コンポーネント設計が必要（フロント・バック構造定義） |
| Units Generation | ✅ 実行 | フロントエンド・バックエンドを並行開発可能な単位に分割 |

### 🟢 CONSTRUCTION PHASE

| ステージ | 判定 | 深度 | 理由 |
|----------|------|------|------|
| Functional Design | ✅ 実行 | Standard | AI生成フローのビジネスロジック設計が必要 |
| NFR Requirements | ⏭️ スキップ | - | モックアップのため本格的NFR不要（REQ-007で十分） |
| NFR Design | ⏭️ スキップ | - | 同上 |
| Infrastructure Design | ⏭️ スキップ | - | インメモリ＋ローカル実行のためインフラ設計不要 |
| Code Generation | ✅ 実行 | Comprehensive | フルスタック実装 |
| Build and Test | ✅ 実行 | Standard | ビルド手順＋基本テスト |

### 🟡 OPERATIONS PHASE

| ステージ | 判定 | 理由 |
|----------|------|------|
| Operations | 🚫 プレースホルダー | モックアップのためデプロイ不要 |

## 3. ユニット構成（提案）

```
Unit 1: バックエンド基盤
  - Spring Boot プロジェクト構築
  - データモデル・インメモリリポジトリ
  - REST API エンドポイント（CRUD）
  - PDF解析サービス（PDFBox）

Unit 2: AI生成サービス
  - Gemini API クライアント
  - 2段階生成ロジック（要約→問題生成）
  - プロンプト設計
  - スキーマバリデーション

Unit 3: フロントエンド
  - Vue 3 プロジェクト構築
  - PDFアップロード画面
  - 問題一覧・編集画面
  - 手動作成・確定フロー
  - API連携
```

## 4. 実行フロー可視化

```mermaid
flowchart TD
    WP["Workflow Planning<br/>✅ 本ステージ"] --> AD["Application Design"]
    AD --> UG["Units Generation"]
    UG --> U1["Unit 1: バックエンド基盤<br/>Functional Design → Code Gen"]
    UG --> U2["Unit 2: AI生成サービス<br/>Functional Design → Code Gen"]
    UG --> U3["Unit 3: フロントエンド<br/>Functional Design → Code Gen"]
    U1 --> BT["Build and Test"]
    U2 --> BT
    U3 --> BT
    BT --> Done["Complete"]

    style WP fill:#4CAF50,color:#fff
    style AD fill:#FFA726,color:#000
    style UG fill:#FFA726,color:#000
    style U1 fill:#81C784,color:#000
    style U2 fill:#81C784,color:#000
    style U3 fill:#81C784,color:#000
    style BT fill:#4CAF50,color:#fff
    style Done fill:#CE93D8,color:#000
```

## 5. 推定作業量

| ユニット | 推定ファイル数 | 主要成果物 |
|----------|---------------|-----------|
| Unit 1: バックエンド基盤 | 8-10 | Controller, Service, Repository, Model, Config |
| Unit 2: AI生成サービス | 4-5 | GeminiClient, GenerationService, Prompts, Schema |
| Unit 3: フロントエンド | 8-10 | Components, Composables, API client, Router |
| ビルド設定 | 3-4 | build.gradle.kts, package.json, vite.config |

**合計**: 約25-30ファイル
