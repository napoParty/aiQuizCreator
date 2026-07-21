package com.example.quizcreator.controller;

import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.dto.ConfirmResponse;
import com.example.quizcreator.model.dto.GenerateResponse;
import com.example.quizcreator.model.dto.QuizRequest;
import com.example.quizcreator.service.QuizService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 問題管理REST APIコントローラー。
 */
@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private static final Logger log = LoggerFactory.getLogger(QuizController.class);

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * PDFから問題を生成する。
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generate(
            @RequestParam("file") MultipartFile file,
            @RequestParam("count") int count) {

        if (count < 1 || count > 30) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "問題数は1〜30の範囲で指定してください。", "type", "INVALID_COUNT"));
        }

        try {
            GenerateResponse response = quizService.generateFromPdf(file, count);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            String type = e.getMessage().contains("スキャンPDF") ? "SCAN_PDF" : "INVALID_FILE";
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage(), "type", type));
        } catch (IOException e) {
            log.error("PDF processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "PDF処理中にエラーが発生しました。", "retryable", true));
        } catch (RuntimeException e) {
            log.error("Generation failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "問題生成中にエラーが発生しました: " + e.getMessage(), "retryable", true));
        }
    }

    /**
     * 手動で問題を作成する。
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody QuizRequest request) {
        try {
            Quiz quiz = quizService.createManual(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 問題一覧を取得する。
     */
    @GetMapping
    public ResponseEntity<List<Quiz>> findAll() {
        return ResponseEntity.ok(quizService.findAll());
    }

    /**
     * 問題を更新する。
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody QuizRequest request) {
        try {
            Quiz quiz = quizService.update(id, request);
            return ResponseEntity.ok(quiz);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 問題を削除する。
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        try {
            quizService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 指定した問題を再生成する。
     */
    @PostMapping("/{id}/regenerate")
    public ResponseEntity<?> regenerate(@PathVariable UUID id) {
        try {
            Quiz quiz = quizService.regenerate(id);
            return ResponseEntity.ok(quiz);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            log.error("Regeneration failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "再生成中にエラーが発生しました: " + e.getMessage(), "retryable", true));
        }
    }

    /**
     * 全問題を確定する。
     */
    @PostMapping("/confirm")
    public ResponseEntity<ConfirmResponse> confirm() {
        ConfirmResponse response = quizService.confirmAll();
        if (response.errors().isEmpty()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
