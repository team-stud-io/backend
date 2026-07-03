package com.io.stud.studio.controller.dto.subject;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;

public record SubjectContentStyleRequest(
        List<String> examFocus,
        @Min(0) @Max(100) Integer essayRatioPercent,
        String difficultyLevel,
        String teacherMemo,
        String mockExamSimilarity,
        String priorityMaterial,
        @Min(0) @Max(100) Integer textbookMemorizationImportance,
        String supplementaryVariation,
        String externalPassageFrequency,
        String memorizationVsApplication,
        String graphProblemFrequency,
        String calculationProblemRatio,
        String conceptVsPrinciple
) {
}
