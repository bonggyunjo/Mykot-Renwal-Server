package com.mrpd.server.global.exeption;

import com.mrpd.server.global.rsdata.RsData;
import jakarta.validation.ConstraintViolationException;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/**
 * 전역 예외 처리 클래스
 *
 * <p>- 애플리케이션 전반에서 발생하는 예외를 잡아 적절한 HTTP 응답과 메시지를 반환 - @RestControllerAdvice를 사용하여 모든 컨트롤러에서 발생하는
 * 예외를 처리
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 비즈니스 로직 예외 처리
     *
     * <p>- BusinessLogicException 발생 시 호출 - ExceptionCode를 기반으로 상태코드와 메시지를 RsData 형식으로 반환
     */
    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<RsData<?>> handleBusinessLogicException(BusinessLogicException ex) {
        ExceptionCode code = ex.getExceptionCode();

        return ResponseEntity.status(HttpStatus.valueOf(code.getStatus()))
                .body(new RsData<>(String.valueOf(code.getStatus()), code.getMessage()));
    }

    /**
     * 요청 값 검증 실패 처리
     *
     * <p>- @Valid, @NotNull 등의 검증에서 실패 시 호출 - 첫 번째 FieldError 메시지를 RsData로 반환
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RsData<?>> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage =
                Objects.requireNonNull(ex.getBindingResult().getFieldError()).getDefaultMessage();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new RsData<>(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorMessage));
    }

    /**
     * - HandlerMethodValidationException 발생 시 호출 (비속어 체크 등 제약 조건 위반) - 메서드
     * 인자(@RequestParam, @PathVariable 등)의 검증 오류 메시지를 추출하여 반환
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<RsData<Void>> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex) {
        String errorMessage =
                ex.getAllErrors().stream()
                        .map(org.springframework.context.MessageSourceResolvable::getDefaultMessage)
                        .findFirst()
                        .orElse("입력 값이 올바르지 않습니다.");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new RsData<>(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorMessage));
    }

    /**
     * 제약 조건 위반 예외 처리
     *
     * <p>- 주로 컨트롤러 파라미터(@RequestParam 등) 검증 실패 시 호출 - 비속어 필터링이 파라미터에 걸려있을 경우 상세 메시지 반환
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<RsData<?>> handleConstraintViolationException(
            ConstraintViolationException ex) {
        String errorMessage = ex.getConstraintViolations().iterator().next().getMessage();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new RsData<>(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorMessage));
    }

    /**
     * JSON 파싱 및 데이터 형식 오류 처리
     *
     * <p>- 요청 데이터 형식이 올바르지 않거나 JSON 파싱에 실패할 경우 호출
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RsData<?>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        new RsData<>(
                                String.valueOf(HttpStatus.BAD_REQUEST.value()),
                                "요청 데이터 형식이 올바르지 않습니다."));
    }

    /**
     * 세션 무효화 관련 예외 처리
     *
     * <p>- JWT 기반 인증 시스템에서는 세션이 없어야 하므로 세션 무효화 오류 발생 시 알림 - 메시지에 "Session was invalidated" 포함 여부로
     * 구분
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<RsData<?>> handleSessionInvalidatedException(IllegalStateException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("Session was invalidated")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            new RsData<>(
                                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                    "인증 시스템 오류가 발생했습니다. 관리자에게 문의하세요."));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new RsData<>(
                                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                "서버 내부 오류가 발생했습니다."));
    }

    /**
     * HTTP 메시지 직렬화 예외 처리
     *
     * <p>- 응답 객체 직렬화 중 오류 발생 시 호출 - 세션 만료 관련 메시지 구분 가능
     */
    @ExceptionHandler(HttpMessageNotWritableException.class)
    public ResponseEntity<RsData<?>> handleHttpMessageNotWritableException(
            HttpMessageNotWritableException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("Session was invalidated")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(
                            new RsData<>(
                                    String.valueOf(HttpStatus.UNAUTHORIZED.value()),
                                    "세션이 만료되었습니다. 다시 로그인해주세요."));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new RsData<>(
                                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                "응답 생성 중 오류가 발생했습니다."));
    }

    /**
     * 처리되지 않은 예외 (Fallback)
     *
     * <p>- 위에서 처리되지 않은 모든 예외를 잡아 로그 출력 후 500 응답 반환 - 운영 환경에서는 printStackTrace 대신 로깅 라이브러리 사용 권장
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RsData<?>> handleGenericException(Exception ex) {
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new RsData<>(
                                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                "서버 내부 오류가 발생했습니다."));
    }
}
