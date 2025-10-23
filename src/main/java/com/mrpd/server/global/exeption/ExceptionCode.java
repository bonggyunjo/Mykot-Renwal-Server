package com.mrpd.servver.global.exeption;

import lombok.Getter;

public enum ExceptionCode {
    // 대충 중복은 409, 없는 리소스 요청이면 404, 인증 실패 401, 권한 없음 403
    USER_NOT_FOUND(404, "유저를 찾을 수 없습니다.");

    @Getter
    private int status;

    @Getter
    private String message;

    ExceptionCode(int code, String message) {
        this.status = code;
        this.message = message;
    }
}
