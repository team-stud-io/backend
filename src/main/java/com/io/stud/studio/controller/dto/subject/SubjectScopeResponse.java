package com.io.stud.studio.controller.dto.subject;

public record SubjectScopeResponse(
        String detailSubject,
        String examRange,
        Integer progressPercent,
        String targetGrade,
        String prevGrade,
        String confidenceLevel,
        String weakPoints
) {
}
