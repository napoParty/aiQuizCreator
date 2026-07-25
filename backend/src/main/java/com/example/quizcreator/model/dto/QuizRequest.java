package com.example.quizcreator.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 問題作成・更新リクエストDTO。
 * Bean Validationにより入力値を宣言的に検証する。
 */
public record QuizRequest(
        @NotBlank(message = "問題文は必須です。")
        String question,

        @Size(min = 4, max = 4, message = "選択肢は4つ必要です。")
        List<@NotBlank(message = "すべての選択肢を入力してください。") String> choices,

        @Min(value = 0, message = "正解インデックスは0〜3の範囲で指定してください。")
        @Max(value = 3, message = "正解インデックスは0〜3の範囲で指定してください。")
        int answerIndex,

        String explanation,
        List<Integer> sourcePages
) {
}
