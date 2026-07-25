package com.example.quizcreator.client;

import com.example.quizcreator.config.GeminiConfig;
import com.example.quizcreator.exception.AiGenerationException;
import tools.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Gemini API クライアント。
 * Spring RestClientによる宣言的HTTP通信と@Retryableによる自動リトライを提供する。
 */
@Component
public class GeminiApiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiApiClient.class);

    private final RestClient restClient;
    private final GeminiConfig config;

    public GeminiApiClient(RestClient.Builder builder, GeminiConfig config) {
        this.config = config;
        this.restClient = builder
                .baseUrl(config.baseUrl())
                .build();
    }

    /**
     * Gemini APIにプロンプトを送信し、テキストレスポンスを取得する。
     * 最大3回リトライし、指数バックオフで待機する。
     *
     * @param prompt 送信するプロンプト
     * @return AIの応答テキスト
     * @throws AiGenerationException API呼出が全リトライ後に失敗した場合
     */
    @Retryable(
            retryFor = AiGenerationException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String call(String prompt) {
        var body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("temperature", 0.7, "maxOutputTokens", 8192)
        );

        try {
            JsonNode response = restClient.post()
                    .uri("/models/{model}:generateContent?key={key}", config.model(), config.apiKey())
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            return extractText(response);
        } catch (AiGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Gemini API呼出失敗: {}", e.getMessage());
            throw new AiGenerationException("Gemini API呼出に失敗しました: " + e.getMessage(), e, true);
        }
    }

    /**
     * Gemini APIレスポンスからテキスト部分を抽出する。
     */
    private String extractText(JsonNode root) {
        if (root == null) {
            throw new AiGenerationException("Gemini APIから空のレスポンスを受信しました。", true);
        }

        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && !candidates.isEmpty()) {
            JsonNode parts = candidates.get(0).path("content").path("parts");
            if (parts.isArray() && !parts.isEmpty()) {
                return parts.get(0).path("text").asText();
            }
        }

        throw new AiGenerationException("Gemini APIレスポンスからテキストを抽出できませんでした。", false);
    }
}
