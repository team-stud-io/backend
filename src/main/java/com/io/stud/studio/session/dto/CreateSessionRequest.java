package com.io.stud.studio.session.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSessionRequest(
        @NotBlank String examType,
        String semester,
        String examRound,
        String goal
) {
}
