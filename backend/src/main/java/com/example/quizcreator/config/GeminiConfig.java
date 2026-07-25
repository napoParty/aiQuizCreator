package com.example.quizcreator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Gemini API設定。イミュータブルなrecordバインディング。
 * 環境変数 GEMINI_API_KEY から読み込む。
 */
@ConfigurationProperties(prefix = "gemini")
public record GeminiConfig(
        String apiKey,
        @DefaultValue("gemini-3.1-flash-lite") String model,
        @DefaultValue("https://generativelanguage.googleapis.com/v1beta") String baseUrl
) {

    /**
     * APIキーが設定されているかどうかを判定する。
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
