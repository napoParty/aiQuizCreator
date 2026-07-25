package com.example.quizcreator.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

/**
 * グローバル例外ハンドラー。
 * 各例外を適切なHTTPステータスとエラーレスポンスに変換する。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 問題が見つからない場合 → 404
     */
    @ExceptionHandler(QuizNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleQuizNotFound(QuizNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage(), "type", "NOT_FOUND"));
    }

    /**
     * 確定済み問題への不正操作 → 409
     */
    @ExceptionHandler(QuizAlreadyConfirmedException.class)
    public ResponseEntity<Map<String, Object>> handleAlreadyConfirmed(QuizAlreadyConfirmedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage(), "type", "ALREADY_CONFIRMED"));
    }

    /**
     * PDF処理エラー → 400 or 500
     */
    @ExceptionHandler(PdfProcessingException.class)
    public ResponseEntity<Map<String, Object>> handlePdfProcessing(PdfProcessingException e) {
        log.error("PDF処理エラー: {}", e.getMessage(), e);
        HttpStatus status = e.isRetryable() ? HttpStatus.INTERNAL_SERVER_ERROR : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(Map.of("error", e.getMessage(), "retryable", e.isRetryable()));
    }

    /**
     * AI生成エラー → 500
     */
    @ExceptionHandler(AiGenerationException.class)
    public ResponseEntity<Map<String, Object>> handleAiGeneration(AiGenerationException e) {
        log.error("AI生成エラー: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage(), "retryable", e.isRetryable()));
    }

    /**
     * Bean Validationエラー（@Valid による検証失敗） → 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(Map.of("error", String.join(" ", errors), "type", "VALIDATION_ERROR"));
    }

    /**
     * 制約違反エラー（@RequestParam への制約等） → 400
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException e) {
        List<String> errors = e.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(Map.of("error", String.join(" ", errors), "type", "VALIDATION_ERROR"));
    }

    /**
     * IllegalArgumentException → 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage(), "type", "BAD_REQUEST"));
    }

    /**
     * IllegalStateException → 409
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage(), "type", "CONFLICT"));
    }

    /**
     * その他の未捕捉例外 → 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception e) {
        log.error("予期しないエラーが発生しました", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "内部エラーが発生しました。", "retryable", false));
    }
}
