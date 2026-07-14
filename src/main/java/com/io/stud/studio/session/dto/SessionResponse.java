package com.io.stud.studio.session.dto;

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
