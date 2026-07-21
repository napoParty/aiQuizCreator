package com.example.quizcreator.model.dto;

import com.example.quizcreator.model.Quiz;

import java.util.List;

/**
 * 問題生成レスポンスDTO。
 */
public record GenerateResponse(
        List<Quiz> quizzes,
        int excludedCount
) {
}
