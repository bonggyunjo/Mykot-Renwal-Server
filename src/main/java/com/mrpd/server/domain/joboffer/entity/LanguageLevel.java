package com.mrpd.server.domain.joboffer.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum LanguageLevel {

    ANY("any", "모두"),
    D2("d2", "D2 레벨"),
    D4("d4", "D4 레벨"),
    E7("e7", "E7 레벨"),
    F2("F2", "F2 레벨");

    private final String value;
    private final String displayName;

    LanguageLevel(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static LanguageLevel fromValue(String value) {
        return Arrays.stream(values())
                .filter(type -> type.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid LanguageLevel: " + value));
    }
}
