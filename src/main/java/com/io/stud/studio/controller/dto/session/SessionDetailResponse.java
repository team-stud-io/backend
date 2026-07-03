package com.io.stud.studio.controller.dto.session;

import com.io.stud.studio.controller.dto.subject.SubjectSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

public record SessionDetailResponse(
        Long sessionId,
        String examType,
        String semester,
        String examRound,
        String goal,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<SubjectSummaryResponse> subjects
) {
}
