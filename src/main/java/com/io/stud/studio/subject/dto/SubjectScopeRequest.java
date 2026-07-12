package com.io.stud.studio.subject.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SubjectScopeRequest(
        String detailSubject,
        @NotBlank String examRange,
        @Min(0) @Max(100) Integer progressPercent,
        String targetGrade,
        String prevGrade,
        String confidenceLevel,
        String weakPoints
) {
}
