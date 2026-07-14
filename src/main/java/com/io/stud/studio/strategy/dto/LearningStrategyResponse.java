package com.io.stud.studio.strategy.dto;

import java.util.List;

public record LearningStrategyResponse(
        Long strategyId,
        Long sessionId,
        String title,
        boolean saved,
        List<String> examBadges,
        List<StrategySummaryMetricResponse> summaryMetrics,
        StrategyStatsResponse stats,
        String aiDiagnosis,
        List<String> insights,
        List<SubjectStrategyCardResponse> subjectCards,
        List<String> strategyDirections
) {
}
