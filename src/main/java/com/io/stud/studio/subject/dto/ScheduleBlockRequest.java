package com.io.stud.studio.subject.dto;

import com.io.stud.studio.subject.entity.ScheduleDayOfWeek;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record ScheduleBlockRequest(
        @NotNull ScheduleDayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {
}
