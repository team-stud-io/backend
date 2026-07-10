package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum SubjectCategory {
    KOREAN("국어"),
    MATH("수학"),
    ENGLISH("영어"),
    SOCIAL_STUDIES("사회탐구"),
    SCIENCE("과학탐구"),
    KOREAN_HISTORY("한국사"),
    CUSTOM("직접입력");

    private final String displayName;

    SubjectCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(category -> category.getDisplayName().equals(value));
    }
}
