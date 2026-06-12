package com.mrpd.server.global;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 승인 상태를 나타내는 열거형 다양한 엔티티에서 사용되는 공통 승인 상태를 정의합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
public enum Status {

    /** 보류 - 승인 대기 중 */
    PENDING("pending"),
    /** 승인됨 - 승인 완료 */
    APPROVED("approved"),
    /** 거절됨 - 승인 거절 */
    REJECTED("rejected"),
    /** 정지됨 - 일시 정지 상태 */
    SUSPENDED("suspended"),
    /** 임시저장 - 작성 중 상태  */
    DRAFT("draft");

    private final String value;

    /**
     * Status 생성자
     *
     * @param value 상태의 문자열 값
     */
    Status(String value) {
        this.value = value;
    }

    /**
     * 상태의 문자열 값을 반환합니다.
     *
     * @return 상태 값 (예: "pending", "approved")
     */
    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * 문자열 값으로부터 Status를 찾아 반환합니다. 대소문자를 구분하지 않습니다.
     *
     * @param value 변환할 문자열 값
     * @return 해당하는 Status enum 값
     * @throws IllegalArgumentException 유효하지 않은 값인 경우
     */
    @JsonCreator
    public static Status fromValue(String value) {
        for (Status status : values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status value: " + value);
    }
}
