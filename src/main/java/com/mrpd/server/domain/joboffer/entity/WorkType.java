package com.mrpd.server.domain.joboffer.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/**
 * 근무 형태를 나타내는 열거형 정규직, 계약직, 파트타임, 인턴 등의 근무 형태를 정의합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
public enum WorkType {

    /** 정규직 */
    FULLTIME("fulltime", "정규직"),
    /** 계약직 */
    CONTRACT("contract", "계약직"),
    /** 파트타임 */
    PARTTIME("parttime", "파트타임"),
    /** 인턴 */
    INTERN("intern", "인턴");

    private final String value;
    private final String displayName;

    /**
     * WorkType 생성자
     *
     * @param value API에서 사용하는 값
     * @param displayName 화면에 표시할 이름
     */
    WorkType(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    /**
     * 화면에 표시할 이름을 반환합니다.
     *
     * @return 표시 이름 (예: "정규직")
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * API에서 사용하는 값을 반환합니다.
     *
     * @return API 값 (예: "fulltime")
     */
    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * 문자열 값으로부터 WorkType을 찾아 반환합니다. 대소문자를 구분하지 않으며, value 또는 displayName으로 검색 가능합니다.
     *
     * @param value 변환할 문자열 값
     * @return 해당하는 WorkType enum 값
     * @throws IllegalArgumentException 유효하지 않은 값인 경우
     */
    @JsonCreator
    public static WorkType fromValue(String value) {
        return Arrays.stream(values())
                .filter(
                        type ->
                                type.value.equalsIgnoreCase(value)
                                        || type.displayName.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid WorkType: " + value));
    }
}
