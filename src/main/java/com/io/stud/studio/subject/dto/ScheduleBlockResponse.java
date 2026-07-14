package com.io.stud.studio.subject.dto;

import com.io.stud.studio.subject.entity.ScheduleDayOfWeek;

import java.time.LocalTime;

public record ScheduleBlockResponse(
        Long scheduleId,
        ScheduleDayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime
) {
}
