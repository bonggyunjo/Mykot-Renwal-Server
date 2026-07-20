package com.mrpd.server.global.exeption;

import lombok.Getter;

/**
 * 예외 코드를 나타내는 enum
 *
 * <p>- 400(BAD_REQUEST): 잘못된 헤더, 파라미터, 요청 형식 등의 오류 - 401(Unauthorized): 인증 키 요청 API 사용시 Request
 * Header의 cid 혹은 Authorization의 값이 잘못되었을 시 - 403(Forbidden): 인증은 성공했지만 접근 권한이 없는 경우 - 404(Not
 * Found): API 요청 중 잘못된 URL로 인해 발생 - 500(Server Error): 서버 내부 에러가 발생할 경우 발생되는 코
 */
public enum ExceptionCode {

    /** 중복은 409, 없는 리소스 요청이면 404, 인증 실패 401, 권한 없음 403 */
    USER_NOT_FOUND(401, "유저를 찾을 수 없습니다."),
    USER_ALREADY_EXISTS(409, "이미 사용 중인 계정 ID입니다."),
    EMAIL_ALREADY_EXISTS(409, "이미 가입된 이메일입니다."),
    EMAIL_NOT_VERIFIED(401, "이메일 인증이 완료되지 않았습니다."),
    INCORRECT_PASSWORD(401, "올바르지 않은 패스워드입니다."),
    INVALID_TOKEN(401, "유효하지 않은 토큰입니다."),
    JOB_OFFER_NOT_FOUND(404, "해당 아이디로 구직 정보를 찾을 수 없습니다"),
    EXPERT_NOT_FOUND(404, "해당 아이디의 전문가 정보를 찾을 수 없습니다."),
    EXPERT_NOT_APPROVED(403, "승인되지 않은 전문가입니다."),
    EXPERT_ALREADY_REGISTERED(409, "이미 등록된 전문가 정보가 있습니다."),
    BENEFIT_PARTNER_NOT_FOUND(404, "해당 아이디의 혜택 파트너 정보를 찾을 수 없습니다."),
    BENEFIT_PARTNER_NOT_APPROVED(403, "승인되지 않은 베네핏 파트너입니다."),
    SUPPORTER_NOT_APPROVED(403, "승인된 서포터즈만 상세 정보를 조회할 수 있습니다."),
    CODE_EXPIRED(401, "인증 코드가 만료되었거나 존재하지 않습니다."),
    CODE_MISMATCH(401, "인증 코드가 일치하지 않습니다."),
    INVALID_WORK_TYPE(400, "유효하지 않은 근무 형태입니다."),
    NOT_OWNER(403, "작성자가 아닙니다."),
    POST_NOT_FOUND(404, "해당 아이디의 게시글을 찾을 수 없습니다."),
    FILE_EMPTY(400, "파일이 비어있습니다."),
    FILE_SIZE_EXCEEDED(400, "파일 크기가 너무 큽니다. (최대 10MB)"),
    FILE_NAME_INVALID(400, "파일명이 유효하지 않습니다."),
    FILE_EXTENSION_INVALID(400, "지원하지 않는 파일 확장자입니다."),
    FILE_SAVE_FAILED(500, "파일 저장에 실패했습니다."),
    FILE_NOT_FOUND(404, "파일을 찾을 수 없습니다."),
    PASSWORD_RESET_TOKEN_NOT_FOUND(404, "비밀번호 재설정 토큰을 찾을 수 없습니다."),
    PASSWORD_RESET_TOKEN_EXPIRED(401, "비밀번호 재설정 토큰이 만료되었습니다."),
    PROFANITY_DETECTED(400, "부적절한 단어가 포함되어 있습니다."),
    PASSWORD_MISMATCH(400, "비밀번호가 일치하지 않습니다."),
    SUPPORTER_APPLICATION_NOT_FOUND(404, "해당 아이디의 서포터즈 신청 정보를 찾을 수 없습니다."),
    ALREADY_APPLIED_SUPPORTER(409, "이미 대기 중이거나 승인된 서포터즈 신청서가 있습니다."),
    UNAUTHORIZED_USER(401, "로그인하지 않은 유저입니다."),
    CATEGORY_NOT_FOUND(404, "올바르지 않은 카테고리입니다."),
    TRANSLATION_API_ERROR(500, "구글 번역 API 호출 중 오류가 발생했습니다."),
    TRANSLATION_KEY_MISSING(401, "번역 API 키가 설정되지 않았거나 유효하지 않습니다."),
    TRANSLATION_QUOTA_EXCEEDED(429, "번역 API의 할당량을 초과했습니다."),
    TRANSLATION_BAD_REQUEST(400, "번역 요청 형식이 올바르지 않습니다."),
    REQUEST_NOT_FOUND(404, "요청을 찾을 수 없습니다."),
    POPUP_NOT_FOUND(404, "해당 아이디의 팝업 정보를 찾을 수 없습니다."),
    INVALID_TIME_RANGE(400, "시작 시간은 종료 시간보다 빨라야 합니다."),
    NOT_ADMIN(403, "관리자가 아닙니다."),
    INTERNAL_SERVER_ERROR(500, "서버 오류입니다."),
    DUPLICATE_LOGIN(401, "다른 브라우저에서 로그인하여 로그아웃됩니다."),
    SUPPORTER_NOT_FOUND(401, "서포터를 찾을 수 없습니다."),
    MEMBER_NOT_FOUND(401, "유저를 찾을 수 없습니다."),
    ROUTE_NOT_FOUND(401, "루트를 찾을 수 없습니다."),
    STORE_NOT_FOUND(401, "매장을 찾을 수 없습니다."),
    API_EXECUTION_FAILED(502, "외부 API 서버로부터 올바른 응답을 받지 못했습니다.");

    @Getter private int status;

    @Getter private String message;

    ExceptionCode(int code, String message) {
        this.status = code;
        this.message = message;
    }
}
