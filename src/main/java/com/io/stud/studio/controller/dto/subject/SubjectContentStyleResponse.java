package com.io.stud.studio.controller.dto.subject;

import java.util.List;

public record SubjectContentStyleResponse(
        List<String> examFocus,
        Integer essayRatioPercent,
        String difficultyLevel,
        String teacherMemo,
        String mockExamSimilarity,
        String priorityMaterial,
        Integer textbookMemorizationImportance,
        String supplementaryVariation,
        String externalPassageFrequency,
        String memorizationVsApplication,
        String graphProblemFrequency,
        String calculationProblemRatio,
        String conceptVsPrinciple
) {
}
