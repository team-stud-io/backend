package com.io.stud.studio.debug.dto;

public record SeedResultResponse(
        Long sessionId,
        int stageCount,
        int todoCount,
        int studyTipCount
) {
}
