package com.io.stud.studio.strategy.service.openai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class OpenAiStrategyClient {

    private static final URI RESPONSES_API_URI = URI.create("https://api.openai.com/v1/responses");

    private final ObjectMapper objectMapper;

    @Value("${app.openai.api-key:}")
    private String apiKey;

    @Value("${app.openai.model:gpt-4o-mini}")
    private String model;

    @Value("${app.openai.timeout-seconds:45}")
    private long timeoutSeconds;

    public OpenAiStrategyResult generate(String inputSnapshotJson) {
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
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody(inputSnapshotJson))))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw CustomException.internalError("OpenAI 전략 생성 요청에 실패했습니다. status=" + response.statusCode());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String outputText = extractOutputText(root);
            GeneratedStrategyPayload payload = objectMapper.readValue(outputText, GeneratedStrategyPayload.class);
            return new OpenAiStrategyResult(root.path("id").asText(null), outputText, payload);
        } catch (IOException e) {
            throw CustomException.internalError("OpenAI 응답을 처리하지 못했습니다: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw CustomException.internalError("OpenAI 전략 생성 요청이 중단되었습니다.");
        }
    }

    private Map<String, Object> requestBody(String inputSnapshotJson) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("input", List.of(
                message("system", systemPrompt()),
                message("user", inputSnapshotJson)
        ));
        body.put("text", Map.of("format", Map.of(
                "type", "json_schema",
                "name", "ai_learning_strategy",
                "strict", true,
                "schema", outputSchema()
        )));
        return body;
    }

    private Map<String, String> message(String role, String content) {
        return Map.of("role", role, "content", content);
    }

    private String systemPrompt() {
        return """
                너는 한국 중고등학생 시험 대비를 돕는 AI 학습 전략 튜터다.
                사용자가 입력한 시험 정보, 과목별 범위, 진도, 출제 스타일, 보유 자료, 스케줄을 근거로 3주 전략을 생성한다.
                출력은 반드시 제공된 JSON schema만 따른다.
                subject_tutor_id는 입력값을 그대로 사용하고, 없는 과목을 만들지 않는다.
                공부 시간은 분 단위 정수로 계산한다.
                긴급도는 긴급, 주의, 여유 중 하나를 사용한다.
                status_color는 긴급=red, 주의=orange, 여유 또는 양호=green 중 하나를 사용한다.
                부족 레벨은 긴급 보완 요, 보완 권장, 꾸준한 보완 중 중 하나를 사용한다.
                exam_badges는 화면 상단 배지 3개(시험명, 가장 가까운 D-day, 과목 수)를 제공한다.
                summary_metrics는 화면 요약 카드 3개(1순위 과목, 하루 목표, 단계 플랜)를 제공한다.
                주차별 subject_plans.tasks는 화면에 표시할 학습 액션 목록이며 label/content 형태로 2개 이상 제공한다.
                학생에게 보여줄 문장은 간결하고 실행 가능하게 작성한다.
                """;
    }

    private String extractOutputText(JsonNode root) {
        JsonNode outputText = root.path("output_text");
        if (outputText.isTextual() && !outputText.asText().isBlank()) {
            return outputText.asText();
        }

        for (JsonNode output : root.path("output")) {
            for (JsonNode content : output.path("content")) {
                JsonNode text = content.path("text");
                if (text.isTextual() && !text.asText().isBlank()) {
                    return text.asText();
                }
            }
        }
        throw CustomException.internalError("OpenAI 응답에서 전략 JSON을 찾을 수 없습니다.");
    }

    private Map<String, Object> outputSchema() {
        return object(
                requiredProperties(
                        property("title", string()),
                        property("stats", object(requiredProperties(
                                property("total_study_minutes", integer()),
                                property("completed_item_count", integer()),
                                property("study_streak_days", integer())
                        ))),
                        property("exam_badges", array(string())),
                        property("summary_metrics", array(object(requiredProperties(
                                property("label", string()),
                                property("value", string())
                        )))),
                        property("ai_diagnosis", string()),
                        property("insights", array(string())),
                        property("subject_cards", array(object(requiredProperties(
                                property("rank", integer()),
                                property("subject_tutor_id", integer()),
                                property("subject_name", string()),
                                property("urgency_level", string()),
                                property("status_color", string()),
                                property("estimated_study_minutes", integer()),
                                property("progress_percent", integer()),
                                property("progress_badge_text", string()),
                                property("description", string()),
                                property("shortage_level", string()),
                                property("shortage_title", string()),
                                property("shortage_detail", string()),
                                property("improvement_direction", string()),
                                property("weekly_review_insights", array(string())),
                                property("next_week_actions", array(string()))
                        )))),
                        property("strategy_directions", array(string())),
                        property("weekly_plans", array(object(requiredProperties(
                                property("week_number", integer()),
                                property("week_title", string()),
                                property("period_text", string()),
                                property("duration_days", integer()),
                                property("status_badge_text", string()),
                                property("streak_banner_text", string()),
                                property("weekly_goal", string()),
                                property("total_progress_percent", integer()),
                                property("exam_ddays", array(object(requiredProperties(
                                        property("d_day", string()),
                                        property("exam_date", string()),
                                        property("date_text", string()),
                                        property("subject_name", string())
                                )))),
                                property("subject_plans", array(object(requiredProperties(
                                        property("subject_tutor_id", integer()),
                                        property("subject_name", string()),
                                        property("urgency_level", string()),
                                        property("status_color", string()),
                                        property("first_cycle_goal", string()),
                                        property("summary_method", string()),
                                        property("more_description", string()),
                                        property("start_action_text", string()),
                                        property("tasks", array(object(requiredProperties(
                                                property("label", string()),
                                                property("content", string())
                                        ))))
                                ))))
                        ))))
                )
        );
    }

    private Map<String, Object> string() {
        return Map.of("type", "string");
    }

    private Map<String, Object> integer() {
        return Map.of("type", "integer");
    }

    private Map<String, Object> array(Map<String, Object> itemSchema) {
        return Map.of("type", "array", "items", itemSchema);
    }

    private Map<String, Object> object(Map<String, Object> requiredProperties) {
        Map<String, Object> properties = new LinkedHashMap<>(requiredProperties);
        return Map.of(
                "type", "object",
                "additionalProperties", false,
                "properties", properties,
                "required", List.copyOf(properties.keySet())
        );
    }

    @SafeVarargs
    private Map<String, Object> requiredProperties(Map.Entry<String, Map<String, Object>>... entries) {
        Map<String, Object> properties = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, Object>> entry : entries) {
            properties.put(entry.getKey(), entry.getValue());
        }
        return properties;
    }

    private Map.Entry<String, Map<String, Object>> property(String name, Map<String, Object> schema) {
        return Map.entry(name, schema);
    }
}
