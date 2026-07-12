package com.io.stud.studio.strategy.service.openai;

import java.util.List;

public record GeneratedStrategyPayload(
        String title,
        Stats stats,
        String aiDiagnosis,
        List<String> insights,
        List<SubjectCard> subjectCards,
        List<String> strategyDirections,
        List<WeeklyPlan> weeklyPlans
) {

    public record Stats(
            int totalStudyMinutes,
            int completedItemCount,
            int studyStreakDays
    ) {
    }

    public record SubjectCard(
            Long subjectTutorId,
            String subjectName,
            int estimatedStudyMinutes,
            int progressPercent,
            String progressBadgeText,
            String shortageLevel,
            String shortageTitle,
            String shortageDetail,
            String improvementDirection,
            List<String> weeklyReviewInsights,
            List<String> nextWeekActions
    ) {
    }

    public record WeeklyPlan(
            int weekNumber,
            String streakBannerText,
            int totalProgressPercent,
            List<WeeklySubjectPlan> subjectPlans
    ) {
    }

    public record WeeklySubjectPlan(
            Long subjectTutorId,
            String subjectName,
            String urgencyLevel,
            String firstCycleGoal,
            String summaryMethod,
            String moreDescription,
            String startActionText
    ) {
    }
}
