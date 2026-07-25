package com.example.quizcreator.exception;

import java.util.UUID;

/**
 * 確定済みの問題に対して編集・削除等の操作を行おうとした場合にスローされる例外。
 */
public class QuizAlreadyConfirmedException extends RuntimeException {

    private final UUID quizId;

    public QuizAlreadyConfirmedException(UUID quizId) {
        super("確定済みの問題は変更できません: " + quizId);
        this.quizId = quizId;
    }

    public UUID getQuizId() {
        return quizId;
    }
}
