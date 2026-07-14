package com.io.stud.studio.strategy.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum AiStrategyGenerationStatus {
    WAITING("대기"),
    ANALYZING("분석중"),
    COMPLETED("완료"),
    FAILED("실패");

    private final String displayName;

    AiStrategyGenerationStatus(String displayName) {
        this.displayName = displayName;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @JsonCreator
    public static AiStrategyGenerationStatus fromDisplayName(String displayName) {
        return Arrays.stream(values())
                .filter(status -> status.displayName.equals(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("잘못된 상태 값입니다: " + displayName));
    }
}
