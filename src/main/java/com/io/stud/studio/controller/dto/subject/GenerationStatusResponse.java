package com.io.stud.studio.controller.dto.subject;

import com.io.stud.studio.domain.SubjectTutorStatus;

import java.time.LocalDateTime;

public record GenerationStatusResponse(
        Long subjectTutorId,
        SubjectTutorStatus status,
        LocalDateTime completedAt
) {
}
