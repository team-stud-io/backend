package com.io.stud.studio.strategy.dto;

public record WeeklySubjectPlanResponse(
        Long subjectTutorId,
        String subjectName,
        String urgencyLevel,
        String firstCycleGoal,
        String summaryMethod,
        String moreDescription,
        String startActionText
) {
}
