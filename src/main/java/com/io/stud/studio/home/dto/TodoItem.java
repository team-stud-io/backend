package com.io.stud.studio.home.dto;

public record TodoItem(
        Long todoId,
        String content,
        boolean isCompleted,
        int displayOrder,
        boolean carriedOver
) {
}
