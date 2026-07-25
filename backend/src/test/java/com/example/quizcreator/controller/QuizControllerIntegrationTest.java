package com.example.quizcreator.controller;

import com.example.quizcreator.exception.AiGenerationException;
import com.example.quizcreator.exception.GlobalExceptionHandler;
import com.example.quizcreator.exception.QuizAlreadyConfirmedException;
import com.example.quizcreator.exception.QuizNotFoundException;
import com.example.quizcreator.model.CreatedBy;
import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.QuizStatus;
import com.example.quizcreator.model.dto.ConfirmResponse;
import com.example.quizcreator.model.dto.GenerateResponse;
import com.example.quizcreator.model.dto.QuizRequest;
import com.example.quizcreator.service.QuizService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * QuizController の結合テスト。
 * @WebMvcTest を使用し、コントローラー層 + GlobalExceptionHandler + Bean Validation を通しで検証する。
 * QuizServiceはモックに差し替え、HTTPリクエスト～レスポンスの変換を確認する。
 */
@WebMvcTest(QuizController.class)
class QuizControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private QuizService quizService;

    @Nested
    @DisplayName("POST /api/quizzes/generate")
    class Generate {

        @Test
        @DisplayName("正常系: PDFアップロードでAI問題が生成される")
        void generatesQuizzesFromPdf() throws Exception {
            List<Quiz> quizzes = List.of(createSampleQuiz(), createSampleQuiz());
            GenerateResponse response = new GenerateResponse(quizzes, 3);

            when(quizService.generateFromPdf(any(), eq(5))).thenReturn(response);

            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", "dummy".getBytes());

            mockMvc.perform(multipart("/api/quizzes/generate")
                            .file(file)
                            .param("count", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.quizzes", hasSize(2)))
                    .andExpect(jsonPath("$.excludedCount").value(3));
        }

        @Test
        @DisplayName("countが0以下の場合は400を返す")
        void rejectsTooSmallCount() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", "dummy".getBytes());

            mockMvc.perform(multipart("/api/quizzes/generate")
                            .file(file)
                            .param("count", "0"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("countが31以上の場合は400を返す")
        void rejectsTooLargeCount() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", "dummy".getBytes());

            mockMvc.perform(multipart("/api/quizzes/generate")
                            .file(file)
                            .param("count", "31"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("PDF処理でIllegalArgumentExceptionが発生した場合は400を返す")
        void returns400WhenInvalidFile() throws Exception {
            when(quizService.generateFromPdf(any(), eq(5)))
                    .thenThrow(new IllegalArgumentException("PDF以外のファイルはアップロードできません。"));

            MockMultipartFile file = new MockMultipartFile(
                    "file", "document.txt", "text/plain", "hello".getBytes());

            mockMvc.perform(multipart("/api/quizzes/generate")
                            .file(file)
                            .param("count", "5"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("BAD_REQUEST"));
        }

        @Test
        @DisplayName("AI生成エラーの場合は500を返す")
        void returns500WhenAiGenerationFails() throws Exception {
            when(quizService.generateFromPdf(any(), eq(5)))
                    .thenThrow(new AiGenerationException("Gemini API呼出失敗", true));

            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.pdf", "application/pdf", "dummy".getBytes());

            mockMvc.perform(multipart("/api/quizzes/generate")
                            .file(file)
                            .param("count", "5"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.retryable").value(true));
        }
    }

    @Nested
    @DisplayName("POST /api/quizzes")
    class Create {

        @Test
        @DisplayName("正常系: 手動問題を作成し201を返す")
        void createsManualQuiz() throws Exception {
            Quiz quiz = createSampleQuiz();
            quiz.setCreatedBy(CreatedBy.MANUAL);
            quiz.setStatus(QuizStatus.MANUAL);

            when(quizService.createManual(any(QuizRequest.class))).thenReturn(quiz);

            QuizRequest request = new QuizRequest(
                    "手動問題文", List.of("A", "B", "C", "D"), 2, "解説", List.of(1));

            mockMvc.perform(post("/api/quizzes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.createdBy").value("MANUAL"))
                    .andExpect(jsonPath("$.status").value("MANUAL"));
        }

        @Test
        @DisplayName("問題文が空の場合は400を返す")
        void rejectsBlankQuestion() throws Exception {
            QuizRequest request = new QuizRequest(
                    "", List.of("A", "B", "C", "D"), 0, "解説", List.of());

            mockMvc.perform(post("/api/quizzes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("選択肢が3つの場合は400を返す")
        void rejectsWrongChoiceCount() throws Exception {
            QuizRequest request = new QuizRequest(
                    "問題文", List.of("A", "B", "C"), 0, "解説", List.of());

            mockMvc.perform(post("/api/quizzes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("answerIndexが範囲外の場合は400を返す")
        void rejectsInvalidAnswerIndex() throws Exception {
            QuizRequest request = new QuizRequest(
                    "問題文", List.of("A", "B", "C", "D"), 5, "解説", List.of());

            mockMvc.perform(post("/api/quizzes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("VALIDATION_ERROR"));
        }
    }

    @Nested
    @DisplayName("GET /api/quizzes")
    class FindAll {

        @Test
        @DisplayName("空の場合は空配列を返す")
        void returnsEmptyList() throws Exception {
            when(quizService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/quizzes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("保存済みの問題を全件返す")
        void returnsAllQuizzes() throws Exception {
            when(quizService.findAll()).thenReturn(List.of(createSampleQuiz(), createSampleQuiz()));

            mockMvc.perform(get("/api/quizzes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)));
        }
    }

    @Nested
    @DisplayName("PUT /api/quizzes/{id}")
    class Update {

        @Test
        @DisplayName("正常系: 問題を更新する")
        void updatesQuiz() throws Exception {
            Quiz quiz = createSampleQuiz();
            quiz.setQuestion("更新問題文");
            quiz.setStatus(QuizStatus.EDITED);

            when(quizService.update(any(UUID.class), any(QuizRequest.class))).thenReturn(quiz);

            QuizRequest request = new QuizRequest(
                    "更新問題文", List.of("新A", "新B", "新C", "新D"), 3, "新解説", List.of(2));

            mockMvc.perform(put("/api/quizzes/{id}", quiz.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.question").value("更新問題文"))
                    .andExpect(jsonPath("$.status").value("EDITED"));
        }

        @Test
        @DisplayName("存在しないIDは404を返す")
        void returns404ForUnknownId() throws Exception {
            UUID id = UUID.randomUUID();
            when(quizService.update(eq(id), any(QuizRequest.class)))
                    .thenThrow(new QuizNotFoundException(id));

            QuizRequest request = new QuizRequest(
                    "問題文", List.of("A", "B", "C", "D"), 0, "解説", List.of());

            mockMvc.perform(put("/api/quizzes/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.type").value("NOT_FOUND"));
        }

        @Test
        @DisplayName("確定済み問題の更新は409を返す")
        void returns409ForConfirmedQuiz() throws Exception {
            UUID id = UUID.randomUUID();
            when(quizService.update(eq(id), any(QuizRequest.class)))
                    .thenThrow(new QuizAlreadyConfirmedException(id));

            QuizRequest request = new QuizRequest(
                    "問題文", List.of("A", "B", "C", "D"), 0, "解説", List.of());

            mockMvc.perform(put("/api/quizzes/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.type").value("ALREADY_CONFIRMED"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/quizzes/{id}")
    class Delete {

        @Test
        @DisplayName("正常系: 問題を削除し204を返す")
        void deletesQuiz() throws Exception {
            UUID id = UUID.randomUUID();
            doNothing().when(quizService).delete(id);

            mockMvc.perform(delete("/api/quizzes/{id}", id))
                    .andExpect(status().isNoContent());

            verify(quizService).delete(id);
        }

        @Test
        @DisplayName("存在しないIDは404を返す")
        void returns404ForUnknownId() throws Exception {
            UUID id = UUID.randomUUID();
            doThrow(new QuizNotFoundException(id)).when(quizService).delete(id);

            mockMvc.perform(delete("/api/quizzes/{id}", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("確定済み問題の削除は409を返す")
        void returns409ForConfirmedQuiz() throws Exception {
            UUID id = UUID.randomUUID();
            doThrow(new QuizAlreadyConfirmedException(id)).when(quizService).delete(id);

            mockMvc.perform(delete("/api/quizzes/{id}", id))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("POST /api/quizzes/{id}/regenerate")
    class Regenerate {

        @Test
        @DisplayName("正常系: 問題を再生成する")
        void regeneratesQuiz() throws Exception {
            UUID id = UUID.randomUUID();
            Quiz regenerated = createSampleQuiz();
            regenerated.setQuestion("再生成問題");

            when(quizService.regenerate(id)).thenReturn(regenerated);

            mockMvc.perform(post("/api/quizzes/{id}/regenerate", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.question").value("再生成問題"));
        }

        @Test
        @DisplayName("存在しないIDは404を返す")
        void returns404ForUnknownId() throws Exception {
            UUID id = UUID.randomUUID();
            when(quizService.regenerate(id)).thenThrow(new QuizNotFoundException(id));

            mockMvc.perform(post("/api/quizzes/{id}/regenerate", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("文書コンテキストがない場合は409を返す")
        void returns409WhenNoContext() throws Exception {
            UUID id = UUID.randomUUID();
            when(quizService.regenerate(id))
                    .thenThrow(new IllegalStateException("文書コンテキストがありません。"));

            mockMvc.perform(post("/api/quizzes/{id}/regenerate", id))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.type").value("CONFLICT"));
        }
    }

    @Nested
    @DisplayName("POST /api/quizzes/confirm")
    class Confirm {

        @Test
        @DisplayName("正常系: 全問題を確定する")
        void confirmsAllQuizzes() throws Exception {
            ConfirmResponse response = new ConfirmResponse(3, List.of());
            when(quizService.confirmAll()).thenReturn(response);

            mockMvc.perform(post("/api/quizzes/confirm"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.confirmedCount").value(3))
                    .andExpect(jsonPath("$.errors", hasSize(0)));
        }

        @Test
        @DisplayName("バリデーションエラーがある場合は400を返す")
        void returns400WhenValidationFails() throws Exception {
            List<ConfirmResponse.ValidationError> errors = List.of(
                    new ConfirmResponse.ValidationError("id-1", List.of("問題文が未入力です。")));
            ConfirmResponse response = new ConfirmResponse(0, errors);
            when(quizService.confirmAll()).thenReturn(response);

            mockMvc.perform(post("/api/quizzes/confirm"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.confirmedCount").value(0))
                    .andExpect(jsonPath("$.errors", hasSize(1)));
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
