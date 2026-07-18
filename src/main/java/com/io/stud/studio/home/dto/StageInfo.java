package com.io.stud.studio.home.dto;

import java.time.LocalDate;

public record StageInfo(
        Long stageId,
        int stageNumber,
        String stageName,
        LocalDate startDate,
        LocalDate endDate
) {
}
