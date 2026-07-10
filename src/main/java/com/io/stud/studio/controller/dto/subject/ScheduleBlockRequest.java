package com.io.stud.studio.controller.dto.subject;

import com.io.stud.studio.domain.ScheduleDayOfWeek;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record ScheduleBlockRequest(
        @NotNull ScheduleDayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {
}
