package com.io.stud.studio.strategy.dto;

public record StrategyStatsResponse(
        int totalStudyMinutes,
        int completedItemCount,
        int studyStreakDays
) {
}
