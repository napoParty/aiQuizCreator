package com.example.quizcreator.exception;

import java.util.UUID;

/**
 * 指定されたIDの問題が見つからない場合にスローされる例外。
 */
public class QuizNotFoundException extends RuntimeException {

    private final UUID quizId;

    public QuizNotFoundException(UUID quizId) {
        super("問題が見つかりません: " + quizId);
        this.quizId = quizId;
    }

    public UUID getQuizId() {
        return quizId;
    }
}
