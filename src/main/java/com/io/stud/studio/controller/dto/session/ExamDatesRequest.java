package com.io.stud.studio.controller.dto.session;

import jakarta.validation.Valid;

import java.util.List;

public record ExamDatesRequest(
        @Valid List<ExamDateAssignmentRequest> assignments
) {
}
