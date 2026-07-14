package com.io.stud.studio.subject.dto;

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
