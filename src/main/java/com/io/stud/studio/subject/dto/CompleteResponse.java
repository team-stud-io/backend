package com.io.stud.studio.subject.dto;

import com.io.stud.studio.subject.entity.SubjectTutorStatus;

public record CompleteResponse(
        Long subjectTutorId,
        SubjectTutorStatus status
) {
}
