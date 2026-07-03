package com.io.stud.studio.service;

import com.io.stud.studio.controller.dto.subject.SubjectSummaryResponse;
import com.io.stud.studio.domain.SubjectScope;
import com.io.stud.studio.domain.SubjectTutor;
import org.springframework.stereotype.Component;

@Component
public class SubjectSummaryMapper {

    private static final int EXAM_RANGE_PREVIEW_LENGTH = 30;

    public SubjectSummaryResponse toResponse(SubjectTutor subjectTutor) {
        SubjectScope scope = subjectTutor.getScope();
        SubjectSummaryResponse.SummaryDetail summary = scope == null ? null
                : new SubjectSummaryResponse.SummaryDetail(
                        previewOf(scope.getExamRange()), scope.getProgressPercent(), scope.getConfidenceLevel());

        return new SubjectSummaryResponse(
                subjectTutor.getId(), subjectTutor.getSubjectCategory(), subjectTutor.getCustomSubjectName(),
                subjectTutor.getDetailSubject(), subjectTutor.getExamDate(), subjectTutor.getStatus(),
                subjectTutor.getDisplayOrder(), summary
        );
    }

    private String previewOf(String examRange) {
        if (examRange == null) {
            return null;
        }
        return examRange.length() <= EXAM_RANGE_PREVIEW_LENGTH
                ? examRange
                : examRange.substring(0, EXAM_RANGE_PREVIEW_LENGTH) + "...";
    }
}
