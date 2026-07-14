package com.io.stud.studio.subject.dto;

import com.io.stud.studio.subject.entity.SubjectTutorStatus;

import java.time.LocalDateTime;

public record GenerationStatusResponse(
        Long subjectTutorId,
        SubjectTutorStatus status,
        LocalDateTime completedAt
) {
}
