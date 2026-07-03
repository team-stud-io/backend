package com.io.stud.studio.controller.dto.subject;

import jakarta.validation.constraints.NotBlank;

public record CreateSubjectRequest(
        @NotBlank String subjectCategory,
        String customSubjectName
) {
}
