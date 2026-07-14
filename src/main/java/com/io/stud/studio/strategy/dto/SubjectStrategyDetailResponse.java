package com.io.stud.studio.strategy.dto;

import java.time.LocalDate;
import java.util.List;

public record SubjectStrategyDetailResponse(
        Long strategyId,
        Long subjectTutorId,
        String subjectName,
        List<FaqResponse> faqs,
        LocalDate reviewStartDate,
        LocalDate reviewEndDate,
        StrategyStatsResponse weeklyReviewStats,
        List<String> weeklyReviewInsights,
        List<String> nextWeekActions,
        ShortageAnalysisResponse shortageAnalysis
) {
}
