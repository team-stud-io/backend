package com.io.stud.studio.home.dto;

import java.time.LocalDate;
import java.util.List;

public record HomeResponse(
        HomeState homeState,
        Today today,
        boolean hasUnreadNotification,
        Dday dday,
        StageProgress stageProgress,
        TutorMessageInfo tutorMessage,
        StageInfo currentStage,
        List<StageInfo> stages,
        StageInfo nextStage,
        List<SubjectTodoGroup> subjectTodos,
        boolean reflectionSubmittedToday
) {

    public record Today(LocalDate date, String dayOfWeek) {
    }

    public record Dday(String examType, String examName, LocalDate examDate, long daysLeft) {
    }

    public record StageProgress(int currentStageNumber, int progressPercent) {
    }

    public record TutorMessageInfo(String tutorName, String content) {
    }
}
