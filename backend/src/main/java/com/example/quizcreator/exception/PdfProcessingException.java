package com.example.quizcreator.exception;

/**
 * PDF処理中にエラーが発生した場合にスローされる例外。
 */
public class PdfProcessingException extends RuntimeException {

    private final boolean retryable;

    public PdfProcessingException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public PdfProcessingException(String message, Throwable cause, boolean retryable) {
        super(message, cause);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
