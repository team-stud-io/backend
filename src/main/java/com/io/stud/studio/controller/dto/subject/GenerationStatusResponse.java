package com.io.stud.studio.controller.dto.subject;

import java.time.LocalDateTime;

public record GenerationStatusResponse(
        Long subjectTutorId,
        String status,
        LocalDateTime completedAt
) {
}
