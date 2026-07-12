package com.io.stud.studio.strategy.dto;

import java.time.LocalDateTime;

public record PlannerApplyResponse(
        Long appliedId,
        Long strategyId,
        String targetType,
        Integer weekNumber,
        Long subjectTutorId,
        LocalDateTime appliedAt
) {
}
