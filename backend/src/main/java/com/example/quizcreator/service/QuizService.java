package com.example.quizcreator.service;

import com.example.quizcreator.exception.QuizAlreadyConfirmedException;
import com.example.quizcreator.exception.QuizNotFoundException;
import com.example.quizcreator.model.CreatedBy;
import com.example.quizcreator.model.DocumentContext;
import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.QuizStatus;
import com.example.quizcreator.model.dto.ConfirmResponse;
import com.example.quizcreator.model.dto.GenerateResponse;
import com.example.quizcreator.model.dto.QuizRequest;
import com.example.quizcreator.repository.InMemoryQuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 問題管理のビジネスロジックを担当するサービス。
 */
@Service
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);

    private final InMemoryQuizRepository repository;
    private final PdfService pdfService;
    private final AiGenerationService aiGenerationService;

    public QuizService(InMemoryQuizRepository repository, PdfService pdfService,
                       AiGenerationService aiGenerationService) {
        this.repository = repository;
        this.pdfService = pdfService;
        this.aiGenerationService = aiGenerationService;
    }

    /**
     * PDFファイルからAI問題を生成する。
     *
     * @param file  アップロードされたPDFファイル
     * @param count 生成する問題数（1-30）
     * @return 生成結果
     */
    public GenerateResponse generateFromPdf(MultipartFile file, int count) throws IOException {
        // PDFバリデーション
        pdfService.validatePdf(file);

        // テキスト抽出
        String text = pdfService.extractText(file);
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("スキャンPDFの可能性があります。テキストを抽出できませんでした。");
        }

        // AI生成実行
        List<Quiz> generated = aiGenerationService.generateQuizzes(text, count, file.getOriginalFilename());

        // リポジトリに保存
        for (Quiz quiz : generated) {
            repository.save(quiz);
        }

        int excludedCount = count - generated.size();
        log.info("Generated {} quizzes ({} excluded) from '{}'",
                generated.size(), excludedCount, file.getOriginalFilename());

        return new GenerateResponse(generated, Math.max(0, excludedCount));
    }

    /**
     * 手動で問題を作成する。
     * バリデーションはBean Validation（@Valid）により自動実行される。
     *
     * @param request 問題リクエスト
     * @return 作成された問題
     */
    public Quiz createManual(QuizRequest request) {
        Quiz quiz = new Quiz(
                CreatedBy.MANUAL,
                request.question(),
                request.choices(),
                request.answerIndex(),
                request.explanation(),
                request.sourcePages(),
                QuizStatus.MANUAL
        );

        return repository.save(quiz);
    }

    /**
     * 問題を更新する。
     *
     * @param id      問題ID
     * @param request 更新リクエスト
     * @return 更新された問題
     */
    public Quiz update(UUID id, QuizRequest request) {
        Quiz quiz = findByIdOrThrow(id);
        ensureNotConfirmed(quiz);

        quiz.setQuestion(request.question());
        quiz.setChoices(request.choices());
        quiz.setAnswerIndex(request.answerIndex());
        quiz.setExplanation(request.explanation());
        quiz.setSourcePages(request.sourcePages());

        // AI生成の問題を編集した場合、ステータスをEDITEDに変更
        if (quiz.getCreatedBy() == CreatedBy.AI) {
            quiz.setStatus(QuizStatus.EDITED);
        }

        return repository.save(quiz);
    }

    /**
     * 問題を削除する。
     *
     * @param id 問題ID
     */
    public void delete(UUID id) {
        Quiz quiz = findByIdOrThrow(id);
        ensureNotConfirmed(quiz);

        repository.deleteById(id);
        log.info("Deleted quiz: {}", id);
    }

    /**
     * 指定した問題を再生成する。
     *
     * @param id 問題ID
     * @return 再生成された問題
     */
    public Quiz regenerate(UUID id) {
        Quiz existing = findByIdOrThrow(id);

        DocumentContext context = repository.getDocumentContext()
                .orElseThrow(() -> new IllegalStateException(
                        "文書コンテキストがありません。PDFを再アップロードしてください。"));

        Quiz regenerated = aiGenerationService.regenerateSingle(context, existing);

        // 既存の問題を置換
        regenerated.setId(existing.getId());
        regenerated.setCreatedAt(existing.getCreatedAt());
        return repository.save(regenerated);
    }

    /**
     * 全問題を確定する。
     *
     * @return 確定結果
     */
    public ConfirmResponse confirmAll() {
        List<Quiz> allQuizzes = repository.findAll();
        List<ConfirmResponse.ValidationError> errors = new ArrayList<>();

        for (Quiz quiz : allQuizzes) {
            List<String> reasons = validateForConfirmation(quiz);
            if (!reasons.isEmpty()) {
                errors.add(new ConfirmResponse.ValidationError(quiz.getId().toString(), reasons));
            }
        }

        if (!errors.isEmpty()) {
            return new ConfirmResponse(0, errors);
        }

        // 全問題を確定
        for (Quiz quiz : allQuizzes) {
            quiz.setStatus(QuizStatus.CONFIRMED);
            repository.save(quiz);
        }

        log.info("Confirmed {} quizzes", allQuizzes.size());
        return new ConfirmResponse(allQuizzes.size(), List.of());
    }

    /**
     * 全問題を取得する。
     *
     * @return 問題一覧
     */
    public List<Quiz> findAll() {
        return repository.findAll();
    }

    // --- Private methods ---

    private Quiz findByIdOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
    }

    private void ensureNotConfirmed(Quiz quiz) {
        if (quiz.getStatus() == QuizStatus.CONFIRMED) {
            throw new QuizAlreadyConfirmedException(quiz.getId());
        }
    }

    private List<String> validateForConfirmation(Quiz quiz) {
        List<String> reasons = new ArrayList<>();

        if (quiz.getQuestion() == null || quiz.getQuestion().isBlank()) {
            reasons.add("問題文が未入力です。");
        }
        if (quiz.getChoices() == null || quiz.getChoices().size() != 4) {
            reasons.add("選択肢が4つ必要です。");
        } else if (quiz.getChoices().stream().anyMatch(c -> c == null || c.isBlank())) {
            reasons.add("空の選択肢があります。");
        }
        if (quiz.getAnswerIndex() < 0 || quiz.getAnswerIndex() > 3) {
            reasons.add("正解インデックスが不正です。");
        }

        return reasons;
    }
}
