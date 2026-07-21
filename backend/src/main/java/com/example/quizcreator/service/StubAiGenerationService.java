package com.example.quizcreator.service;

import com.example.quizcreator.model.CreatedBy;
import com.example.quizcreator.model.DocumentContext;
import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.QuizStatus;
import com.example.quizcreator.repository.InMemoryQuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * AI生成サービスのスタブ実装。
 * Gemini APIキーが設定されていない場合のフォールバック。
 * Unit 2でGemini実装が提供された場合はそちらが優先される。
 */
@Service
@ConditionalOnMissingBean(name = "geminiAiGenerationService")
public class StubAiGenerationService implements AiGenerationService {

    private static final Logger log = LoggerFactory.getLogger(StubAiGenerationService.class);

    private final InMemoryQuizRepository repository;

    public StubAiGenerationService(InMemoryQuizRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Quiz> generateQuizzes(String text, int count, String fileName) {
        log.warn("Using STUB AI generation service. Set GEMINI_API_KEY for real generation.");

        // 文書コンテキストを保存
        DocumentContext context = new DocumentContext(text, "（スタブ要約）", fileName);
        repository.saveDocumentContext(context);

        List<Quiz> quizzes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Quiz quiz = new Quiz(
                    CreatedBy.AI,
                    "【スタブ】サンプル問題 " + (i + 1) + ": この文書の主要なテーマは何ですか？",
                    List.of(
                            "選択肢A: サンプル回答1",
                            "選択肢B: サンプル回答2",
                            "選択肢C: サンプル回答3",
                            "選択肢D: サンプル回答4"
                    ),
                    0,
                    "これはスタブ生成による解説です。実際のAI生成ではGemini APIを使用します。",
                    List.of(1),
                    QuizStatus.GENERATED
            );
            quizzes.add(quiz);
        }

        return quizzes;
    }

    @Override
    public Quiz regenerateSingle(DocumentContext context, Quiz existing) {
        log.warn("Using STUB regeneration. Set GEMINI_API_KEY for real regeneration.");

        return new Quiz(
                CreatedBy.AI,
                "【再生成スタブ】新しいサンプル問題: この文書で述べられている結論は何ですか？",
                List.of(
                        "選択肢A: 再生成回答1",
                        "選択肢B: 再生成回答2",
                        "選択肢C: 再生成回答3",
                        "選択肢D: 再生成回答4"
                ),
                1,
                "これはスタブ再生成による解説です。",
                existing.getSourcePages(),
                QuizStatus.GENERATED
        );
    }
}
