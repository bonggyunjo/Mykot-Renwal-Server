package com.mrpd.server.domain.loginhistory.entity;

/**
 * 로그인 상태를 나타내는 열거형
 * 
 * @author MRPD Team
 * @version 1.0.0
 */
public enum LoginStatus {

    /** 로그인 성공 */
    SUCCESS("success"),
    /** 로그인 실패 */
    FAILURE("failure");

    private final String value;

    LoginStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
