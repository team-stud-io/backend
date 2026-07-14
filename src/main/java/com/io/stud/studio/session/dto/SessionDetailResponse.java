package com.io.stud.studio.session.dto;

import com.io.stud.studio.subject.dto.SubjectSummaryResponse;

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
