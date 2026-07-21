package com.example.quizcreator.service;

import com.example.quizcreator.client.GeminiApiClient;
import com.example.quizcreator.config.GeminiConfig;
import com.example.quizcreator.model.CreatedBy;
import com.example.quizcreator.model.DocumentContext;
import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.QuizStatus;
import com.example.quizcreator.repository.InMemoryQuizRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Gemini APIを使用したAI問題生成サービス。
 * GEMINI_API_KEYが設定されている場合にのみアクティブになる。
 */
@Service("geminiAiGenerationService")
@Primary
@ConditionalOnProperty(name = "gemini.api-key", matchIfMissing = false)
public class GeminiAiGenerationService implements AiGenerationService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiGenerationService.class);

    private final GeminiApiClient geminiClient;
    private final GeminiConfig geminiConfig;
    private final InMemoryQuizRepository repository;
    private final ObjectMapper objectMapper;

    public GeminiAiGenerationService(GeminiApiClient geminiClient, GeminiConfig geminiConfig,
                                     InMemoryQuizRepository repository, ObjectMapper objectMapper) {
        this.geminiClient = geminiClient;
        this.geminiConfig = geminiConfig;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Quiz> generateQuizzes(String text, int count, String fileName) {
        log.info("Starting 2-stage generation: {} questions from '{}'", count, fileName);

        // 第1段階: 文書要約
        String summary = summarizeDocument(text);
        log.info("Stage 1 complete: document summarized");

        // 文書コンテキストを保存（再生成用）
        DocumentContext context = new DocumentContext(text, summary, fileName);
        repository.saveDocumentContext(context);

        // 第2段階: 問題生成
        List<Quiz> quizzes = generateQuestions(summary, text, count);
        log.info("Stage 2 complete: {} valid quizzes generated", quizzes.size());

        return quizzes;
    }

    @Override
    public Quiz regenerateSingle(DocumentContext context, Quiz existing) {
        log.info("Regenerating single quiz: {}", existing.getId());

        String prompt = buildRegeneratePrompt(context, existing);
        String response = geminiClient.call(prompt);

        List<Quiz> parsed = parseQuizResponse(response);
        if (parsed.isEmpty()) {
            throw new RuntimeException("再生成結果のパースに失敗しました。");
        }

        Quiz regenerated = parsed.getFirst();
        regenerated.setStatus(QuizStatus.GENERATED);
        regenerated.setCreatedBy(CreatedBy.AI);
        return regenerated;
    }

    /**
     * 第1段階: 文書要約
     */
    private String summarizeDocument(String text) {
        String prompt = """
                あなたは教育コンテンツ分析の専門家です。以下の文書を分析し、JSON形式で構造化要約を作成してください。

                ## 出力形式（JSON）
                ```json
                {
                  "documentTitle": "推定されるタイトル",
                  "mainTheme": "文書全体の主題",
                  "purpose": "文書の目的",
                  "conclusion": "文書の結論や要点",
                  "chapters": [
                    {
                      "title": "章タイトル",
                      "keyTopics": ["トピック1", "トピック2", "トピック3"],
                      "keyConcepts": ["概念1", "概念2"]
                    }
                  ],
                  "crossCuttingThemes": ["文書全体を通じたテーマ1", "テーマ2"],
                  "keyRelationships": ["概念Aと概念Bの関連", "概念Cが概念Dに与える影響"]
                }
                ```

                ## 注意事項
                - 章立てが明確でない場合はトピックの区切りで分割してください
                - crossCuttingThemesには複数の章にまたがるテーマを記載してください
                - keyRelationshipsには概念間の関連性を記載してください
                - JSONのみを出力してください（```jsonブロック不要）

                ## 文書テキスト
                """ + text;

        return geminiClient.call(prompt);
    }

    /**
     * 第2段階: 問題生成
     */
    private List<Quiz> generateQuestions(String summary, String text, int count) {
        String prompt = """
                あなたは教育評価の専門家です。以下の文書と要約を基に、文書全体の理解度を測る4択問題を%d問作成してください。

                ## 絶対的な制約（必ず守ること）
                1. 文書内の複数箇所の情報を統合しなければ解けない問題を優先すること
                2. 文書全体のテーマ・目的・結論を問う問題を含めること
                3. 単一の文をそのまま抜き出せば答えられる問題を生成しないこと
                4. 「本文によると」「筆者は」等のメタ表現を問題文に使わないこと
                5. 誤答選択肢は文書内の別概念を用い、もっともらしいものにすること
                6. 「すべて正しい」「上記のいずれでもない」等の逃げ選択肢を使わないこと

                ## 出力形式（JSON配列）
                ```json
                [
                  {
                    "question": "問題文",
                    "choices": ["選択肢1", "選択肢2", "選択肢3", "選択肢4"],
                    "answerIndex": 0,
                    "explanation": "正解の根拠と解説",
                    "sourcePages": [1, 3]
                  }
                ]
                ```

                ## 注意事項
                - answerIndexは0始まり（0〜3）
                - sourcePages: 関連するページ番号の配列（不明な場合は空配列[]）
                - 問題文・選択肢・解説はすべて日本語で記述すること
                - JSONのみを出力してください（```jsonブロック不要）

                ## 文書の要約
                %s

                ## 文書全文
                %s
                """.formatted(count, summary, text);

        String response = geminiClient.call(prompt);
        return parseQuizResponse(response);
    }

    /**
     * 再生成プロンプト
     */
    private String buildRegeneratePrompt(DocumentContext context, Quiz existing) {
        return """
                あなたは教育評価の専門家です。以下の文書から、既存の問題とは異なる新しい4択問題を1問作成してください。

                ## 絶対的な制約
                1. 文書内の複数箇所の情報を統合しなければ解けない問題を優先
                2. 単一の文をそのまま抜き出せば答えられる問題を生成しない
                3. 「本文によると」等のメタ表現を使わない
                4. 誤答選択肢は文書内の別概念を用いる
                5. 「すべて正しい」等の逃げ選択肢を使わない
                6. 以下の既存問題と同じ内容にしないこと

                ## 既存問題（これと異なる問題を作成）
                %s

                ## 出力形式（JSON配列、1要素）
                ```json
                [
                  {
                    "question": "問題文",
                    "choices": ["選択肢1", "選択肢2", "選択肢3", "選択肢4"],
                    "answerIndex": 0,
                    "explanation": "正解の根拠と解説",
                    "sourcePages": [1]
                  }
                ]
                ```

                ## 文書の要約
                %s

                ## 文書全文
                %s
                """.formatted(existing.getQuestion(), context.getSummary(), context.getFullText());
    }

    /**
     * AIレスポンスからQuizリストをパースする。
     * スキーマ不適合の問題は除外する。
     */
    private List<Quiz> parseQuizResponse(String response) {
        List<Quiz> validQuizzes = new ArrayList<>();

        try {
            // JSONブロックを抽出（```json ... ``` がある場合に対応）
            String json = extractJson(response);

            JsonNode arrayNode = objectMapper.readTree(json);
            if (!arrayNode.isArray()) {
                log.warn("AI response is not a JSON array");
                return validQuizzes;
            }

            for (JsonNode node : arrayNode) {
                try {
                    Quiz quiz = parseAndValidateQuiz(node);
                    if (quiz != null) {
                        validQuizzes.add(quiz);
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid quiz entry: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", e.getMessage());
        }

        return validQuizzes;
    }

    /**
     * JSONノードからQuizオブジェクトを生成し、スキーマバリデーションを行う。
     */
    private Quiz parseAndValidateQuiz(JsonNode node) {
        String question = node.path("question").asText(null);
        JsonNode choicesNode = node.path("choices");
        int answerIndex = node.path("answerIndex").asInt(-1);
        String explanation = node.path("explanation").asText("");
        JsonNode sourcePagesNode = node.path("sourcePages");

        // バリデーション
        if (question == null || question.isBlank()) return null;
        if (!choicesNode.isArray() || choicesNode.size() != 4) return null;
        if (answerIndex < 0 || answerIndex > 3) return null;

        List<String> choices = new ArrayList<>();
        for (JsonNode choice : choicesNode) {
            String text = choice.asText(null);
            if (text == null || text.isBlank()) return null;
            choices.add(text);
        }

        List<Integer> sourcePages = new ArrayList<>();
        if (sourcePagesNode.isArray()) {
            for (JsonNode page : sourcePagesNode) {
                sourcePages.add(page.asInt());
            }
        }

        return new Quiz(CreatedBy.AI, question, choices, answerIndex, explanation, sourcePages, QuizStatus.GENERATED);
    }

    /**
     * レスポンスからJSON部分を抽出する。
     * マークダウンコードブロックで囲まれている場合にも対応。
     */
    private String extractJson(String response) {
        String trimmed = response.trim();

        // ```json ... ``` パターン
        if (trimmed.startsWith("```")) {
            int start = trimmed.indexOf('\n');
            int end = trimmed.lastIndexOf("```");
            if (start != -1 && end > start) {
                return trimmed.substring(start + 1, end).trim();
            }
        }

        // [ で始まる場合はそのまま
        if (trimmed.startsWith("[")) {
            return trimmed;
        }

        // { で始まる場合（単一オブジェクト）→ 配列に変換
        if (trimmed.startsWith("{")) {
            return "[" + trimmed + "]";
        }

        return trimmed;
    }
}
