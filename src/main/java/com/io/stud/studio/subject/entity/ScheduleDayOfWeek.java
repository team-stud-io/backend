package com.io.stud.studio.subject.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum ScheduleDayOfWeek {
    MONDAY("월"),
    TUESDAY("화"),
    WEDNESDAY("수"),
    THURSDAY("목"),
    FRIDAY("금"),
    SATURDAY("토"),
    SUNDAY("일");

    private final String displayName;

    ScheduleDayOfWeek(String displayName) {
        this.displayName = displayName;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @JsonCreator
    public static ScheduleDayOfWeek fromDisplayName(String displayName) {
        return Arrays.stream(values())
                .filter(day -> day.displayName.equals(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("잘못된 요일 값입니다: " + displayName));
    }
}
