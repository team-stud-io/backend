package com.io.stud.studio.home.dto;

import java.util.List;

public record TodoDetailResponse(
        Long todoId,
        String subjectCategory,
        String todoContent,
        int stageNumber,
        String stageName,
        String tutorName,
        Integer recommendedTimeMin,
        Integer recommendedTimeMax,
        List<StudyTipItem> studyTips
) {

    public record StudyTipItem(int displayOrder, String title, String content) {
    }
}
