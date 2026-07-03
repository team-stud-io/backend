package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum SubjectCategory {
    국어, 수학, 영어, 사회탐구, 과학탐구, 한국사, 직접입력;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(category -> category.name().equals(value));
    }
}
