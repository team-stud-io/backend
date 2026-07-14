package com.io.stud.studio.session.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ExamDateAssignmentRequest(
        @NotNull LocalDate date,
        @NotBlank String subjectCategory,
        String customSubjectName
) {
}
