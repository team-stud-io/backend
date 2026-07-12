package com.io.stud.studio.strategy.dto;

import java.util.List;

public record DDayPlanResponse(
        Long strategyId,
        int weekNumber,
        String streakBannerText,
        int totalProgressPercent,
        List<WeeklySubjectPlanResponse> subjectPlans
) {
}
