package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Builder
@Schema(description = "사용자 목록 조회용 응답 데이터")
public class UserListResponse {

    @Schema(description = "사용자 고유 식별자(ID)", example = "1")
    private Long id;

    @Schema(description = "로그인 아이디", example = "mrpd123")
    private String accountId;

    @Schema(description = "이메일 주소", example = "user@example.com")
    private String email;

    @Schema(description = "가입 일시", example = "2026-01-19T14:00:00")
    private Instant createdAt;

    @Translate(type = Translate.TranslationType.NICKNAME)
    @Schema(description = "닉네임", example = "마이콧매니아")
    private String nickName;

    @Translate
    @Schema(description = "사용자 실명", example = "홍길동")
    private String name;

    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phoneNum;

    @Schema(description = "사용자 권한 (USER, ADMIN)", example = "USER")
    private String role;

    @Schema(description = "사용 언어 코드 (ko, en)", example = "ko")
    private String language;

    @Schema(description = "총 누적 이용 시간 (단위: 초)", example = "3600")
    private Long totalStayDuration;

    @Schema(description = "탈퇴 로그", example = "사용자 본인")
    private String withdrawalType;
}
