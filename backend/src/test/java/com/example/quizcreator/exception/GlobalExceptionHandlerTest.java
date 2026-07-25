package com.example.quizcreator.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * GlobalExceptionHandler の単体テスト。
 * 各例外に対して適切なHTTPステータスとレスポンスボディが返されることを検証する。
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Nested
    @DisplayName("QuizNotFoundException")
    class QuizNotFoundTests {

        @Test
        @DisplayName("404 NOT_FOUND を返す")
        void returns404() {
            UUID id = UUID.randomUUID();
            var exception = new QuizNotFoundException(id);

            ResponseEntity<Map<String, Object>> response = handler.handleQuizNotFound(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).containsEntry("type", "NOT_FOUND");
            assertThat((String) response.getBody().get("error")).contains(id.toString());
        }
    }

    @Nested
    @DisplayName("QuizAlreadyConfirmedException")
    class AlreadyConfirmedTests {

        @Test
        @DisplayName("409 CONFLICT を返す")
        void returns409() {
            UUID id = UUID.randomUUID();
            var exception = new QuizAlreadyConfirmedException(id);

            ResponseEntity<Map<String, Object>> response = handler.handleAlreadyConfirmed(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody()).containsEntry("type", "ALREADY_CONFIRMED");
            assertThat((String) response.getBody().get("error")).contains(id.toString());
        }
    }

    @Nested
    @DisplayName("PdfProcessingException")
    class PdfProcessingTests {

        @Test
        @DisplayName("リトライ不可の場合は400 BAD_REQUESTを返す")
        void returns400WhenNotRetryable() {
            var exception = new PdfProcessingException("PDF以外のファイルです", false);

            ResponseEntity<Map<String, Object>> response = handler.handlePdfProcessing(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).containsEntry("retryable", false);
        }

        @Test
        @DisplayName("リトライ可能な場合は500 INTERNAL_SERVER_ERRORを返す")
        void returns500WhenRetryable() {
            var exception = new PdfProcessingException("PDF処理中にエラー", true);

            ResponseEntity<Map<String, Object>> response = handler.handlePdfProcessing(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).containsEntry("retryable", true);
        }
    }

    @Nested
    @DisplayName("AiGenerationException")
    class AiGenerationTests {

        @Test
        @DisplayName("500 INTERNAL_SERVER_ERROR を返す")
        void returns500() {
            var exception = new AiGenerationException("API呼出失敗", true);

            ResponseEntity<Map<String, Object>> response = handler.handleAiGeneration(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).containsEntry("retryable", true);
            assertThat(response.getBody()).containsEntry("error", "API呼出失敗");
        }
    }

    @Nested
    @DisplayName("MethodArgumentNotValidException")
    class ValidationTests {

        @Test
        @DisplayName("400 BAD_REQUEST とバリデーションエラーメッセージを返す")
        void returns400WithValidationErrors() {
            var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
            bindingResult.addError(new FieldError("request", "question", "問題文は必須です。"));
            bindingResult.addError(new FieldError("request", "choices", "選択肢は4つ必要です。"));

            var exception = new MethodArgumentNotValidException(null, bindingResult);

            ResponseEntity<Map<String, Object>> response = handler.handleValidation(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).containsEntry("type", "VALIDATION_ERROR");
            String errorMessage = (String) response.getBody().get("error");
            assertThat(errorMessage).contains("問題文は必須です。");
            assertThat(errorMessage).contains("選択肢は4つ必要です。");
        }
    }

    @Nested
    @DisplayName("IllegalArgumentException")
    class IllegalArgumentTests {

        @Test
        @DisplayName("400 BAD_REQUEST を返す")
        void returns400() {
            var exception = new IllegalArgumentException("不正な入力です");

            ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).containsEntry("type", "BAD_REQUEST");
            assertThat(response.getBody()).containsEntry("error", "不正な入力です");
        }
    }

    @Nested
    @DisplayName("IllegalStateException")
    class IllegalStateTests {

        @Test
        @DisplayName("409 CONFLICT を返す")
        void returns409() {
            var exception = new IllegalStateException("不正な状態遷移");

            ResponseEntity<Map<String, Object>> response = handler.handleConflict(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody()).containsEntry("type", "CONFLICT");
        }
    }

    @Nested
    @DisplayName("予期しない例外")
    class UnexpectedExceptionTests {

        @Test
        @DisplayName("500 INTERNAL_SERVER_ERROR と汎用メッセージを返す")
        void returns500WithGenericMessage() {
            var exception = new RuntimeException("予期しないエラー");

            ResponseEntity<Map<String, Object>> response = handler.handleUnexpected(exception);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).containsEntry("error", "内部エラーが発生しました。");
            assertThat(response.getBody()).containsEntry("retryable", false);
        }
    }
}
