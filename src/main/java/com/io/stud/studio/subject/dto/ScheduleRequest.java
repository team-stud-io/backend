package com.io.stud.studio.subject.dto;

import jakarta.validation.Valid;

import java.util.List;

public record ScheduleRequest(
        @Valid List<ScheduleBlockRequest> blocks
) {
}
