package com.io.stud.studio.subject.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum SubjectTutorStatus {
    INPUT_IN_PROGRESS("입력중"),
    GENERATING("생성중"),
    COMPLETED("완료"),
    FAILED("실패");

    private final String displayName;

    SubjectTutorStatus(String displayName) {
        this.displayName = displayName;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @JsonCreator
    public static SubjectTutorStatus fromDisplayName(String displayName) {
        return Arrays.stream(values())
                .filter(status -> status.displayName.equals(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("잘못된 상태 값입니다: " + displayName));
    }
}
