package com.mrpd.server.domain.joboffer.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum WorkType {

    FULLTIME("fulltime", "정규직"),
    CONTRACT("contract", "계약직"),
    PARTTIME("parttime", "파트타임"),
    INTERN("intern", "인턴");

    private final String value;
    private final String displayName;

    WorkType(String value, String displayName) {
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
    public static WorkType fromValue(String value) {
        return Arrays.stream(values())
                .filter(type ->
                        type.value.equalsIgnoreCase(value) ||
                                type.displayName.equalsIgnoreCase(value)
                )
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid WorkType: " + value));
    }

}
