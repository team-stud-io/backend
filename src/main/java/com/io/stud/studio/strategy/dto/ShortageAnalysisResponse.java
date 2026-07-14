package com.io.stud.studio.strategy.dto;

public record ShortageAnalysisResponse(
        String level,
        String title,
        String detail,
        String improvementDirection
) {
}
