package com.io.stud.studio.subject.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSubjectRequest(
        @NotBlank String subjectCategory,
        String customSubjectName
) {
}
