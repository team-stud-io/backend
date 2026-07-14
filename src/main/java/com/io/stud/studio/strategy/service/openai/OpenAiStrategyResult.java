package com.io.stud.studio.strategy.service.openai;

public record OpenAiStrategyResult(
        String responseId,
        String outputJson,
        GeneratedStrategyPayload payload
) {
}
