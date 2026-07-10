package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum ImageType {
    PRINT_PHOTO("프린트사진"),
    PAST_EXAM_ARCHIVE("기출_족보");

    private final String displayName;

    ImageType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.getDisplayName().equals(value));
    }
}
