package com.io.stud.studio.strategy.dto;

import jakarta.validation.constraints.NotBlank;

public record PlannerApplyRequest(
        @NotBlank(message = "반영 대상을 선택해주세요.")
        String targetType,
        Integer weekNumber,
        Long subjectTutorId
) {
}
