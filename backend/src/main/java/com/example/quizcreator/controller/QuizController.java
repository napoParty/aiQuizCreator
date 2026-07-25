package com.example.quizcreator.controller;

import com.example.quizcreator.model.Quiz;
import com.example.quizcreator.model.dto.ConfirmResponse;
import com.example.quizcreator.model.dto.GenerateResponse;
import com.example.quizcreator.model.dto.QuizRequest;
import com.example.quizcreator.service.QuizService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * 問題管理REST APIコントローラー。
 * 例外処理はGlobalExceptionHandlerに委譲し、各メソッドは正常系のみに集中する。
 */
@RestController
@RequestMapping("/api/quizzes")
@Validated
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * PDFから問題を生成する。
     */
    @PostMapping("/generate")
    public ResponseEntity<GenerateResponse> generate(
            @RequestParam("file") MultipartFile file,
            @RequestParam("count") @Min(value = 1, message = "問題数は1〜30の範囲で指定してください。")
            @Max(value = 30, message = "問題数は1〜30の範囲で指定してください。") int count) throws IOException {
        return ResponseEntity.ok(quizService.generateFromPdf(file, count));
    }

    /**
     * 手動で問題を作成する。
     */
    @PostMapping
    public ResponseEntity<Quiz> create(@Valid @RequestBody QuizRequest request) {
        Quiz quiz = quizService.createManual(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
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
    public ResponseEntity<Quiz> update(@PathVariable UUID id, @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(quizService.update(id, request));
    }

    /**
     * 問題を削除する。
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        quizService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 指定した問題を再生成する。
     */
    @PostMapping("/{id}/regenerate")
    public ResponseEntity<Quiz> regenerate(@PathVariable UUID id) {
        return ResponseEntity.ok(quizService.regenerate(id));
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
