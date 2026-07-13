package com.io.stud.studio.strategy.dto;

public record SubjectStrategyCardResponse(
        int rank,
        Long subjectTutorId,
        String subjectName,
        String urgencyLevel,
        String statusColor,
        int estimatedStudyMinutes,
        int progressPercent,
        String progressBadgeText,
        String description
) {
}
