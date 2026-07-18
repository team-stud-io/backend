package com.io.stud.studio.home.dto;

import java.util.List;

public record SubjectTodoGroup(
        Long subjectTutorId,
        String subjectCategory,
        String customSubjectName,
        List<TodoItem> todos
) {
}
