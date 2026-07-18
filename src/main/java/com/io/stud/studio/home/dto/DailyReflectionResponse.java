package com.io.stud.studio.home.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DailyReflectionResponse(
        Long reflectionId,
        LocalDate reflectionDate,
        String content,
        LocalDateTime createdAt
) {
}
