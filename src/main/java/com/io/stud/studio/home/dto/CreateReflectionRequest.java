package com.io.stud.studio.home.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReflectionRequest(
        @NotBlank @Size(max = 400) String content
) {
}
