package com.io.stud.studio.common.validation;

import java.util.Arrays;

public enum ImageType {
    프린트사진, 기출_족보;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.name().equals(value));
    }
}
