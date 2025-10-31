package com.mrpd.server.domain.expert.entity;

/**
 * 전문가 정보 공개 여부를 나타내는 열거형
 * 전문가 프로필의 공개 범위를 설정합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
public enum Visibility {

    /** 공개 - 모든 사용자에게 공개 */
    PUBLIC("public"),
    /** 비공개 목록 - 링크로만 접근 가능 */
    UNLISTED("unlisted"),
    /** 비공개 - 본인만 볼 수 있음 */
    PRIVATE("private");

    private final String value;

    /**
     * Visibility 생성자
     *
     * @param value 공개 여부의 문자열 값
     */
    Visibility(String value) {
        this.value = value;
    }

    /**
     * 공개 여부의 문자열 값을 반환합니다.
     *
     * @return 공개 여부 값 (예: "public", "unlisted", "private")
     */
    public String getValue() {
        return value;
    }
}
