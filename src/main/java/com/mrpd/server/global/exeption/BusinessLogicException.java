package com.mrpd.server.global.exeption;

import lombok.Getter;

/**
 * 비즈니스 로직에서 발생하는 예외를 표현하는 커스텀 예외 클래스
 *
 * <p>특징:
 * - ExceptionCode를 포함하여 예외 종류와 메시지를 관리
 * - 서비스 계층에서 발생한 예외를 GlobalExceptionHandler에서 처리
 *
 * <p>사용 예시:
 * <pre>
 *     if(user == null) {
 *         throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
 *     }
 * </pre>
 */
public class BusinessLogicException extends RuntimeException {

    /**
     * 예외 코드 정보
     */
    @Getter
    private ExceptionCode exceptionCode;

    /**
     * ExceptionCode를 받아 예외를 생성
     *
     * @param exceptionCode 예외 코드 정보
     */
    public BusinessLogicException(ExceptionCode exceptionCode) {
        super(exceptionCode.getMessage());
        this.exceptionCode = exceptionCode;
    }
}