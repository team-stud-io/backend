package com.io.stud.studio.strategy.dto;

import java.util.List;

public record DDayPlanResponse(
        Long strategyId,
        int weekNumber,
        String weekTitle,
        String periodText,
        int durationDays,
        String statusBadgeText,
        String streakBannerText,
        String weeklyGoal,
        int totalProgressPercent,
        List<ExamDdayResponse> examDdays,
        List<WeeklySubjectPlanResponse> subjectPlans
) {
}
