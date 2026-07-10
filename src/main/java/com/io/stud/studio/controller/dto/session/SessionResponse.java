package com.io.stud.studio.controller.dto.session;

import java.time.LocalDateTime;

public record SessionResponse(
        Long sessionId,
        String examType,
        String semester,
        String examRound,
        String goal,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
