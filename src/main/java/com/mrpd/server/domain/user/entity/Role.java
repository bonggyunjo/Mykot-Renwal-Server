package com.mrpd.server.domain.user.entity;

import java.util.Arrays;

/**
 * 사용자 역할을 나타내는 열거형 시스템 내에서 사용자의 권한을 구분하기 위해 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
public enum Role {

    /** 관리자 권한 */
    ADMIN("admin"),
    /** 일반 사용자 권한 */
    USER("user"),

    SUPPORTER("supporter"),
    GUEST("guest");

    private final String value;

    /**
     * Role 생성자
     *
     * @param value 역할의 문자열 값
     */
    Role(String value) {
        this.value = value;
    }

    /**
     * 역할의 문자열 값을 반환합니다.
     *
     * @return 역할 값 (예: "admin", "user")
     */
    public String getValue() {
        return value;
    }

    /**
     * 문자열 값으로부터 Role을 찾아 반환합니다.
     *
     * @param value 변환할 문자열 값
     * @return 해당하는 Role enum 값
     * @throws IllegalArgumentException 유효하지 않은 값인 경우
     */
    public static Role fromValue(String value) {
        return Arrays.stream(Role.values())
                .filter(role -> role.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid role value: " + value));
    }
}
