package com.io.stud.studio.debug.dto;

import java.time.LocalDate;

public record AdvanceDayResponse(
        Long sessionId,
        LocalDate newDate,
        int carriedOverTodoCount
) {
}
