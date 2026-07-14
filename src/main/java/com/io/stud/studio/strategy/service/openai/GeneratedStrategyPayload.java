package com.io.stud.studio.strategy.service.openai;

import java.util.List;

public record GeneratedStrategyPayload(
        String title,
        Stats stats,
        List<String> examBadges,
        List<SummaryMetric> summaryMetrics,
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

    public record SummaryMetric(
            String label,
            String value
    ) {
    }

    public record SubjectCard(
            int rank,
            Long subjectTutorId,
            String subjectName,
            String urgencyLevel,
            String statusColor,
            int estimatedStudyMinutes,
            int progressPercent,
            String progressBadgeText,
            String description,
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
            String weekTitle,
            String periodText,
            int durationDays,
            String statusBadgeText,
            String streakBannerText,
            String weeklyGoal,
            int totalProgressPercent,
            List<ExamDday> examDdays,
            List<WeeklySubjectPlan> subjectPlans
    ) {
    }

    public record ExamDday(
            String dDay,
            String examDate,
            String dateText,
            String subjectName
    ) {
    }

    public record WeeklySubjectPlan(
            Long subjectTutorId,
            String subjectName,
            String urgencyLevel,
            String statusColor,
            String firstCycleGoal,
            String summaryMethod,
            String moreDescription,
            String startActionText,
            List<WeeklySubjectTask> tasks
    ) {
    }

    public record WeeklySubjectTask(
            String label,
            String content
    ) {
    }
}
