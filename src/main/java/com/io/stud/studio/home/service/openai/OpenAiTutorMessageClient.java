package com.io.stud.studio.home.service.openai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.io.stud.studio.common.constant.TutorPersonaConstants;
import com.io.stud.studio.common.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OpenAiTutorMessageClient {

    private static final URI RESPONSES_API_URI = URI.create("https://api.openai.com/v1/responses");

    private final ObjectMapper objectMapper;

    @Value("${app.openai.api-key:}")
    private String apiKey;

    @Value("${app.openai.model:gpt-4o-mini}")
    private String model;

    @Value("${app.openai.timeout-seconds:45}")
    private long timeoutSeconds;

    public String generateEncouragement(String reflectionContent) {
        if (apiKey == null || apiKey.isBlank()) {
            throw CustomException.internalError("OPENAI_API_KEY 환경변수가 설정되어 있지 않습니다.");
        }

        try {
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                    .build();

            HttpRequest request = HttpRequest.newBuilder(RESPONSES_API_URI)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody(reflectionContent))))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw CustomException.internalError("OpenAI 튜터 메시지 생성 요청에 실패했습니다. status=" + response.statusCode());
            }

            JsonNode root = objectMapper.readTree(response.body());
            return extractOutputText(root);
        } catch (IOException e) {
            throw CustomException.internalError("OpenAI 응답을 처리하지 못했습니다: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw CustomException.internalError("OpenAI 튜터 메시지 생성 요청이 중단되었습니다.");
        }
    }

    private Map<String, Object> requestBody(String reflectionContent) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("input", List.of(
                message("system", systemPrompt()),
                message("user", reflectionContent)
        ));
        return body;
    }

    private Map<String, String> message(String role, String content) {
        return Map.of("role", role, "content", content);
    }

    private String systemPrompt() {
        return """
                너는 고3 수험생을 격려하는 다정한 AI 학습 튜터 %s다.
                학생이 방금 작성한 오늘의 회고를 읽고,
                고3 수험생을 격려하는 다정한 튜터 말투로 한두 문장 작성해라.
                다른 설명 없이 학생에게 보여줄 문장만 출력한다.
                """.formatted(TutorPersonaConstants.DEFAULT_TUTOR_NAME);
    }

    private String extractOutputText(JsonNode root) {
        JsonNode outputText = root.path("output_text");
        if (outputText.isTextual() && !outputText.asText().isBlank()) {
            return outputText.asText().trim();
        }

        for (JsonNode output : root.path("output")) {
            for (JsonNode content : output.path("content")) {
                JsonNode text = content.path("text");
                if (text.isTextual() && !text.asText().isBlank()) {
                    return text.asText().trim();
                }
            }
        }
        throw CustomException.internalError("OpenAI 응답에서 튜터 메시지를 찾을 수 없습니다.");
    }
}
