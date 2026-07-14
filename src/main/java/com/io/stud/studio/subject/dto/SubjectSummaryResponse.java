package com.io.stud.studio.subject.dto;

import com.io.stud.studio.subject.entity.SubjectTutorStatus;

import java.time.LocalDate;

public record SubjectSummaryResponse(
        Long subjectTutorId,
        String subjectCategory,
        String customSubjectName,
        String detailSubject,
        LocalDate examDate,
        SubjectTutorStatus status,
        int displayOrder,
        SummaryDetail summary
) {

    public record SummaryDetail(
            String examRangePreview,
            Integer progressPercent,
            String confidenceLevel
    ) {
    }
}
