package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum ExamType {
    NAESHIN("내신"),
    MOCK_EXAM("모의고사"),
    SUNEUNG("수능");

    private final String displayName;

    ExamType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.getDisplayName().equals(value));
    }
}
