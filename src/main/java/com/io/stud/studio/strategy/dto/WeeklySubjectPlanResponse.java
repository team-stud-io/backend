package com.io.stud.studio.strategy.dto;

public record WeeklySubjectPlanResponse(
        Long subjectTutorId,
        String subjectName,
        String urgencyLevel,
        String statusColor,
        String firstCycleGoal,
        String summaryMethod,
        String moreDescription,
        String startActionText,
        java.util.List<WeeklySubjectTaskResponse> tasks
) {
}
