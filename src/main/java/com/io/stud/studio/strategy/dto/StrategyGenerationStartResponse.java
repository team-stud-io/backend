package com.io.stud.studio.strategy.dto;

import com.io.stud.studio.strategy.entity.AiStrategyGenerationStatus;

public record StrategyGenerationStartResponse(
        Long jobId,
        Long sessionId,
        AiStrategyGenerationStatus status,
        int pollingIntervalMs,
        String loadingTitle,
        String loadingMessage
) {
}
