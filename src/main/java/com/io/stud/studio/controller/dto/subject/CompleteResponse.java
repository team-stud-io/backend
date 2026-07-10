package com.io.stud.studio.controller.dto.subject;

import com.io.stud.studio.domain.SubjectTutorStatus;

public record CompleteResponse(
        Long subjectTutorId,
        SubjectTutorStatus status
) {
}
