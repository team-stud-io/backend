package com.io.stud.studio.controller.dto.subject;

import com.io.stud.studio.domain.ScheduleDayOfWeek;

import java.time.LocalTime;

public record ScheduleBlockResponse(
        Long scheduleId,
        ScheduleDayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime
) {
}
