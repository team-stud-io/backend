package com.io.stud.studio.controller.dto.subject;

import jakarta.validation.Valid;

import java.util.List;

public record ScheduleRequest(
        @Valid List<ScheduleBlockRequest> blocks
) {
}
