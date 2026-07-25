package com.example.quizcreator.exception;

/**
 * AI問題生成処理中にエラーが発生した場合にスローされる例外。
 */
public class AiGenerationException extends RuntimeException {

    private final boolean retryable;

    public AiGenerationException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public AiGenerationException(String message, Throwable cause, boolean retryable) {
        super(message, cause);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
