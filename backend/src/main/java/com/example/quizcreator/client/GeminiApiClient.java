package com.example.quizcreator.client;

import com.example.quizcreator.config.GeminiConfig;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Gemini API クライアント。HTTP通信とリトライロジックを提供する。
 */
@Component
public class GeminiApiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiApiClient.class);
    private static final int MAX_RETRIES = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private final GeminiConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiApiClient(GeminiConfig config, ObjectMapper objectMapper) {
        this.config = config;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Gemini APIにプロンプトを送信し、テキストレスポンスを取得する。
     *
     * @param prompt 送信するプロンプト
     * @return AIの応答テキスト
     * @throws RuntimeException API呼出が全リトライ後に失敗した場合
     */
    public String call(String prompt) {
        String url = String.format("%s/models/%s:generateContent?key=%s",
                config.getBaseUrl(), config.getModel(), config.getApiKey());

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                },
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 8192
                )
        );

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                String jsonBody = objectMapper.writeValueAsString(requestBody);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .timeout(TIMEOUT)
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    return extractText(response.body());
                }

                log.warn("Gemini API returned status {}: {} (attempt {}/{})",
                        response.statusCode(), response.body(), attempt, MAX_RETRIES);

            } catch (IOException | InterruptedException e) {
                log.warn("Gemini API call failed (attempt {}/{}): {}", attempt, MAX_RETRIES, e.getMessage());
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Gemini API呼出が中断されました。", e);
                }
            }

            // 指数バックオフ
            if (attempt < MAX_RETRIES) {
                try {
                    Thread.sleep((long) Math.pow(2, attempt) * 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("リトライ待機中に中断されました。", e);
                }
            }
        }

        throw new RuntimeException("Gemini API呼出が " + MAX_RETRIES + " 回の再試行後も失敗しました。");
    }

    /**
     * Gemini APIレスポンスからテキスト部分を抽出する。
     */
    private String extractText(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    return parts.get(0).path("text").asText();
                }
            }
            throw new RuntimeException("Gemini APIレスポンスからテキストを抽出できませんでした。");
        } catch (RuntimeException e) {
            throw new RuntimeException("Gemini APIレスポンスの解析に失敗しました。", e);
        }
    }
}
