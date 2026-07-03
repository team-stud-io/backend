package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum ExamType {
    내신, 모의고사, 수능;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.name().equals(value));
    }
}
