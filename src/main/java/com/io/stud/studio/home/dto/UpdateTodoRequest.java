package com.io.stud.studio.home.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTodoRequest(
        @NotNull Boolean isCompleted
) {
}
