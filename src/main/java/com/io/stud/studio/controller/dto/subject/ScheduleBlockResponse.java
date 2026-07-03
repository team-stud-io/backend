package com.io.stud.studio.controller.dto.subject;

import java.time.LocalTime;

public record ScheduleBlockResponse(
        Long scheduleId,
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime
) {
}
