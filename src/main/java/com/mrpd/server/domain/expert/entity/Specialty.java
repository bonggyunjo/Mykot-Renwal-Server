package com.mrpd.server.domain.expert.entity;

/**
 * 전문가의 전문 분야를 나타내는 열거형
 * 전문가가 제공하는 서비스의 분야를 구분합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
public enum Specialty {

    /** 행정사 */
    ADMINISTRATIVE("행정사"),
    /** 노무사 */
    LABOL_ATTORNEY("노무사"),
    /** 변호사 */
    LAWYER("변호사"),
    /** 세무/회계 */
    TAX_ACCOUNTING("세무/회계"),
    /** 유학 컨설팅 */
    CONSULTING("유학 컨설팅"),
    /** 통번역 */
    INTERPERTATION("통번역");

    private final String value;

    /**
     * Specialty 생성자
     *
     * @param value 전문 분야의 표시 이름
     */
    Specialty(String value) {
        this.value = value;
    }

    /**
     * 전문 분야의 표시 이름을 반환합니다.
     *
     * @return 전문 분야 이름 (예: "행정사", "노무사")
     */
    public String getValue() {
        return value;
    }
}
