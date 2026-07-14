package com.io.stud.studio.session.dto;

import jakarta.validation.Valid;

import java.util.List;

public record ExamDatesRequest(
        @Valid List<ExamDateAssignmentRequest> assignments
) {
}
