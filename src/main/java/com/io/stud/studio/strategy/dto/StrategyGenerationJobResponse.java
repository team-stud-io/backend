package com.io.stud.studio.strategy.dto;

import com.io.stud.studio.strategy.entity.AiStrategyGenerationStatus;

import java.time.LocalDateTime;

public record StrategyGenerationJobResponse(
        Long jobId,
        Long sessionId,
        AiStrategyGenerationStatus status,
        int progressPercent,
        Long strategyId,
        LocalDateTime completedAt,
        String errorMessage
) {
}
