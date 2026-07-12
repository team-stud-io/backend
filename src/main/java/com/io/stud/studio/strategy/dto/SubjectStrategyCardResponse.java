package com.io.stud.studio.strategy.dto;

public record SubjectStrategyCardResponse(
        Long subjectTutorId,
        String subjectName,
        int estimatedStudyMinutes,
        int progressPercent,
        String progressBadgeText
) {
}
