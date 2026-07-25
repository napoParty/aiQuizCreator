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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * QuizService の単体テスト。
 * PdfService と AiGenerationService をモックに差し替えてビジネスロジックを検証する。
 */
@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private PdfService pdfService;

    @Mock
    private AiGenerationService aiGenerationService;

    private InMemoryQuizRepository repository;
    private QuizService quizService;

    @BeforeEach
    void setUp() {
        repository = new InMemoryQuizRepository();
        quizService = new QuizService(repository, pdfService, aiGenerationService);
    }

    @Nested
    @DisplayName("generateFromPdf")
    class GenerateFromPdf {

        @Test
        @DisplayName("正常系: PDFからAI問題を生成しリポジトリに保存する")
        void generatesAndSavesQuizzes() throws IOException {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", "dummy".getBytes());
            List<Quiz> generated = List.of(createSampleQuiz(), createSampleQuiz());

            when(pdfService.extractText(file)).thenReturn("抽出されたテキスト");
            when(aiGenerationService.generateQuizzes(eq("抽出されたテキスト"), eq(5), eq("test.pdf")))
                    .thenReturn(generated);

            GenerateResponse response = quizService.generateFromPdf(file, 5);

            assertThat(response.quizzes()).hasSize(2);
            assertThat(response.excludedCount()).isEqualTo(3);
            assertThat(repository.findAll()).hasSize(2);
            verify(pdfService).validatePdf(file);
        }

        @Test
        @DisplayName("テキスト抽出結果が空の場合はIllegalArgumentExceptionをスローする")
        void throwsWhenTextIsBlank() throws IOException {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "scan.pdf", "application/pdf", "dummy".getBytes());

            when(pdfService.extractText(file)).thenReturn("");

            assertThatThrownBy(() -> quizService.generateFromPdf(file, 5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("スキャンPDF");
        }

        @Test
        @DisplayName("テキスト抽出結果がnullの場合はIllegalArgumentExceptionをスローする")
        void throwsWhenTextIsNull() throws IOException {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "scan.pdf", "application/pdf", "dummy".getBytes());

            when(pdfService.extractText(file)).thenReturn(null);

            assertThatThrownBy(() -> quizService.generateFromPdf(file, 5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("スキャンPDF");
        }
    }

    @Nested
    @DisplayName("createManual")
    class CreateManual {

        @Test
        @DisplayName("正常系: 手動問題を作成しリポジトリに保存する")
        void createsAndSavesManualQuiz() {
            QuizRequest request = new QuizRequest(
                    "手動問題文",
                    List.of("A", "B", "C", "D"),
                    1,
                    "解説",
                    List.of(1)
            );

            Quiz result = quizService.createManual(request);

            assertThat(result.getCreatedBy()).isEqualTo(CreatedBy.MANUAL);
            assertThat(result.getStatus()).isEqualTo(QuizStatus.MANUAL);
            assertThat(result.getQuestion()).isEqualTo("手動問題文");
            assertThat(result.getAnswerIndex()).isEqualTo(1);
            assertThat(repository.findById(result.getId())).isPresent();
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("正常系: AI生成問題を編集するとステータスがEDITEDになる")
        void updatesAiQuizToEdited() {
            Quiz quiz = createSampleQuiz();
            repository.save(quiz);

            QuizRequest request = new QuizRequest(
                    "更新後の問題文",
                    List.of("新A", "新B", "新C", "新D"),
                    2,
                    "新解説",
                    List.of(3)
            );

            Quiz updated = quizService.update(quiz.getId(), request);

            assertThat(updated.getQuestion()).isEqualTo("更新後の問題文");
            assertThat(updated.getStatus()).isEqualTo(QuizStatus.EDITED);
            assertThat(updated.getAnswerIndex()).isEqualTo(2);
        }

        @Test
        @DisplayName("手動問題の編集ではステータスはMANUALのまま")
        void manualQuizKeepsStatus() {
            Quiz quiz = new Quiz(CreatedBy.MANUAL, "問題", List.of("A", "B", "C", "D"),
                    0, "解説", List.of(), QuizStatus.MANUAL);
            repository.save(quiz);

            QuizRequest request = new QuizRequest("更新問題", List.of("A", "B", "C", "D"),
                    1, "更新解説", List.of());

            Quiz updated = quizService.update(quiz.getId(), request);

            assertThat(updated.getStatus()).isEqualTo(QuizStatus.MANUAL);
        }

        @Test
        @DisplayName("存在しないIDで更新するとQuizNotFoundExceptionをスローする")
        void throwsWhenQuizNotFound() {
            UUID fakeId = UUID.randomUUID();
            QuizRequest request = new QuizRequest("問題", List.of("A", "B", "C", "D"),
                    0, "解説", List.of());

            assertThatThrownBy(() -> quizService.update(fakeId, request))
                    .isInstanceOf(QuizNotFoundException.class);
        }

        @Test
        @DisplayName("確定済み問題を更新するとQuizAlreadyConfirmedExceptionをスローする")
        void throwsWhenQuizIsConfirmed() {
            Quiz quiz = createSampleQuiz();
            quiz.setStatus(QuizStatus.CONFIRMED);
            repository.save(quiz);

            QuizRequest request = new QuizRequest("問題", List.of("A", "B", "C", "D"),
                    0, "解説", List.of());

            assertThatThrownBy(() -> quizService.update(quiz.getId(), request))
                    .isInstanceOf(QuizAlreadyConfirmedException.class);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("正常系: 問題を削除する")
        void deletesQuiz() {
            Quiz quiz = createSampleQuiz();
            repository.save(quiz);

            quizService.delete(quiz.getId());

            assertThat(repository.findById(quiz.getId())).isEmpty();
        }

        @Test
        @DisplayName("存在しないIDで削除するとQuizNotFoundExceptionをスローする")
        void throwsWhenQuizNotFound() {
            assertThatThrownBy(() -> quizService.delete(UUID.randomUUID()))
                    .isInstanceOf(QuizNotFoundException.class);
        }

        @Test
        @DisplayName("確定済み問題を削除するとQuizAlreadyConfirmedExceptionをスローする")
        void throwsWhenQuizIsConfirmed() {
            Quiz quiz = createSampleQuiz();
            quiz.setStatus(QuizStatus.CONFIRMED);
            repository.save(quiz);

            assertThatThrownBy(() -> quizService.delete(quiz.getId()))
                    .isInstanceOf(QuizAlreadyConfirmedException.class);
        }
    }

    @Nested
    @DisplayName("regenerate")
    class Regenerate {

        @Test
        @DisplayName("正常系: 問題を再生成して既存IDを維持する")
        void regeneratesWithSameId() {
            Quiz existing = createSampleQuiz();
            repository.save(existing);
            DocumentContext context = new DocumentContext("テキスト", "要約", "test.pdf");
            repository.saveDocumentContext(context);

            Quiz regenerated = new Quiz(CreatedBy.AI, "再生成問題", List.of("A", "B", "C", "D"),
                    2, "新解説", List.of(1), QuizStatus.GENERATED);
            when(aiGenerationService.regenerateSingle(any(DocumentContext.class), any(Quiz.class)))
                    .thenReturn(regenerated);

            Quiz result = quizService.regenerate(existing.getId());

            assertThat(result.getId()).isEqualTo(existing.getId());
            assertThat(result.getCreatedAt()).isEqualTo(existing.getCreatedAt());
            assertThat(result.getQuestion()).isEqualTo("再生成問題");
        }

        @Test
        @DisplayName("文書コンテキストがない場合はIllegalStateExceptionをスローする")
        void throwsWhenNoDocumentContext() {
            Quiz existing = createSampleQuiz();
            repository.save(existing);

            assertThatThrownBy(() -> quizService.regenerate(existing.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("文書コンテキスト");
        }
    }

    @Nested
    @DisplayName("confirmAll")
    class ConfirmAll {

        @Test
        @DisplayName("正常系: 全問題を確定する")
        void confirmsAllQuizzes() {
            Quiz quiz1 = createSampleQuiz();
            Quiz quiz2 = createSampleQuiz();
            repository.save(quiz1);
            repository.save(quiz2);

            ConfirmResponse response = quizService.confirmAll();

            assertThat(response.confirmedCount()).isEqualTo(2);
            assertThat(response.errors()).isEmpty();
            assertThat(repository.findById(quiz1.getId()).get().getStatus()).isEqualTo(QuizStatus.CONFIRMED);
            assertThat(repository.findById(quiz2.getId()).get().getStatus()).isEqualTo(QuizStatus.CONFIRMED);
        }

        @Test
        @DisplayName("バリデーションエラーがある場合は確定せずエラーを返す")
        void returnsErrorsWhenValidationFails() {
            Quiz invalidQuiz = new Quiz(CreatedBy.AI, "", List.of("A", "B", "C", "D"),
                    0, "解説", List.of(), QuizStatus.GENERATED);
            repository.save(invalidQuiz);

            ConfirmResponse response = quizService.confirmAll();

            assertThat(response.confirmedCount()).isEqualTo(0);
            assertThat(response.errors()).hasSize(1);
            assertThat(response.errors().get(0).reasons()).contains("問題文が未入力です。");
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("全問題を取得する")
        void returnsAllQuizzes() {
            repository.save(createSampleQuiz());
            repository.save(createSampleQuiz());

            List<Quiz> result = quizService.findAll();

            assertThat(result).hasSize(2);
        }
    }

    // --- ヘルパーメソッド ---

    private Quiz createSampleQuiz() {
        return new Quiz(
                CreatedBy.AI,
                "テスト問題文",
                List.of("選択肢1", "選択肢2", "選択肢3", "選択肢4"),
                0,
                "解説テキスト",
                List.of(1, 2),
                QuizStatus.GENERATED
        );
    }
}
