package com.example.quizcreator.model.dto;

import java.util.List;

/**
 * 問題作成・更新リクエストDTO。
 */
public record QuizRequest(
        String question,
        List<String> choices,
        int answerIndex,
        String explanation,
        List<Integer> sourcePages
) {
}
